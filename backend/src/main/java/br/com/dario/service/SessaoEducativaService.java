package br.com.dario.service;

import br.com.dario.dto.educacao.resposta.RegistrarRespostaEducativaRequest;
import br.com.dario.dto.educacao.resposta.RespostaEducativaResponse;
import br.com.dario.dto.educacao.sessao.IniciarSessaoEducativaRequest;
import br.com.dario.dto.educacao.sessao.SessaoEducativaResponse;
import br.com.dario.enums.OrigemXp;
import br.com.dario.enums.StatusSessaoEducativa;
import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.ConteudoEducativo;
import br.com.dario.model.EtapaEducativa;
import br.com.dario.model.OpcaoEtapa;
import br.com.dario.model.RespostaEducativa;
import br.com.dario.model.SessaoEducativa;
import br.com.dario.model.Usuario;
import br.com.dario.repository.ConteudoEducativoRepository;
import br.com.dario.repository.EtapaEducativaRepository;
import br.com.dario.repository.OpcaoEtapaRepository;
import br.com.dario.repository.RespostaEducativaRepository;
import br.com.dario.repository.SessaoEducativaRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SessaoEducativaService {

  private static final int XP_POR_SESSAO = 25;

  private final SessaoEducativaRepository sessaoEducativaRepository;
  private final ConteudoEducativoRepository conteudoEducativoRepository;
  private final EtapaEducativaRepository etapaEducativaRepository;
  private final OpcaoEtapaRepository opcaoEtapaRepository;
  private final RespostaEducativaRepository respostaEducativaRepository;
  private final UsuarioRepository usuarioRepository;
  private final OpcaoEtapaService opcaoEtapaService;
  private final MovimentacaoXpService movimentacaoXpService;

  @Transactional
  public SessaoEducativaResponse iniciar(
      IniciarSessaoEducativaRequest request, Authentication authentication) {

    UUID usuarioId = obterUsuarioAutenticado(authentication);

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    ConteudoEducativo conteudo =
        conteudoEducativoRepository
            .findById(request.conteudoId())
            .orElseThrow(
                () -> new RecursoNaoEncontradoException("Conteúdo educativo não encontrado."));

    if (!conteudo.getDisponivel()) {
      throw new IllegalStateException("Este conteúdo educativo não está disponível.");
    }

    EtapaEducativa primeiraEtapa =
        etapaEducativaRepository
            .findFirstByConteudo_IdOrderByOrdemAsc(conteudo.getId())
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "Este conteúdo educativo ainda não possui etapas cadastradas."));

    SessaoEducativa sessao = new SessaoEducativa(usuario, conteudo, primeiraEtapa);

    sessaoEducativaRepository.save(sessao);

    if (primeiraEtapa.getTipo() == TipoEtapaEducativa.FINALIZACAO) {
      concluirSessao(sessao);
    }

    return montarResponse(sessao);
  }

  public List<SessaoEducativaResponse> listarMinhasSessoes(Authentication authentication) {

    UUID usuarioId = obterUsuarioAutenticado(authentication);

    return sessaoEducativaRepository.findByUsuario_IdOrderByIniciadaEmDesc(usuarioId).stream()
        .map(this::montarResponse)
        .toList();
  }

  public SessaoEducativaResponse buscarMinhaSessao(
      Integer sessaoId, Authentication authentication) {

    UUID usuarioId = obterUsuarioAutenticado(authentication);

    SessaoEducativa sessao = buscarSessaoDoUsuario(sessaoId, usuarioId);

    return montarResponse(sessao);
  }

  @Transactional
  public RespostaEducativaResponse registrarResposta(
      Integer sessaoId, RegistrarRespostaEducativaRequest request, Authentication authentication) {

    UUID usuarioId = obterUsuarioAutenticado(authentication);

    SessaoEducativa sessao = buscarSessaoDoUsuario(sessaoId, usuarioId);

    validarSessaoEmAndamento(sessao);

    EtapaEducativa etapaAtual = sessao.getEtapaAtual();

    if (etapaAtual == null || etapaAtual.getTipo() != TipoEtapaEducativa.PERGUNTA) {
      throw new IllegalStateException("A etapa atual não permite o registro de respostas.");
    }

    if (!etapaAtual.getId().equals(request.etapaId())) {
      throw new IllegalArgumentException(
          "A etapa informada não corresponde à etapa atual da sessão.");
    }

    if (respostaEducativaRepository.existsBySessao_IdAndEtapa_Id(sessaoId, etapaAtual.getId())) {
      throw new IllegalStateException("Esta pergunta já foi respondida nesta sessão.");
    }

    OpcaoEtapa opcao =
        opcaoEtapaRepository
            .findById(request.opcaoId())
            .orElseThrow(
                () -> new RecursoNaoEncontradoException("Opção educativa não encontrada."));

    if (!opcao.getEtapa().getId().equals(etapaAtual.getId())) {
      throw new IllegalArgumentException("A opção selecionada não pertence à pergunta atual.");
    }

    RespostaEducativa resposta = new RespostaEducativa(sessao, etapaAtual, opcao);

    respostaEducativaRepository.save(resposta);

    avancarParaProximaEtapa(sessao, etapaAtual, opcao.getProximaEtapaId());

    return RespostaEducativaResponse.fromEntity(resposta);
  }

  @Transactional
  public SessaoEducativaResponse avancarMensagem(Integer sessaoId, Authentication authentication) {

    UUID usuarioId = obterUsuarioAutenticado(authentication);

    SessaoEducativa sessao = buscarSessaoDoUsuario(sessaoId, usuarioId);

    validarSessaoEmAndamento(sessao);

    EtapaEducativa etapaAtual = sessao.getEtapaAtual();

    if (etapaAtual == null || etapaAtual.getTipo() != TipoEtapaEducativa.MENSAGEM) {
      throw new IllegalStateException(
          "Somente etapas do tipo MENSAGEM podem ser avançadas desta forma.");
    }

    avancarParaProximaEtapa(sessao, etapaAtual, etapaAtual.getProximaEtapaId());

    return montarResponse(sessao);
  }

  private void avancarParaProximaEtapa(
      SessaoEducativa sessao, EtapaEducativa etapaAtual, Integer proximaEtapaId) {

    if (proximaEtapaId == null) {
      proximaEtapaId = etapaAtual.getProximaEtapaId();
    }

    if (proximaEtapaId == null) {
      throw new IllegalStateException("A etapa atual não possui uma próxima etapa configurada.");
    }

    EtapaEducativa proximaEtapa =
        etapaEducativaRepository
            .findByIdAndConteudo_Id(proximaEtapaId, sessao.getConteudo().getId())
            .orElseThrow(
                () ->
                    new RecursoNaoEncontradoException(
                        "Próxima etapa não encontrada neste conteúdo educativo."));

    sessao.definirEtapaAtual(proximaEtapa);

    if (proximaEtapa.getTipo() == TipoEtapaEducativa.FINALIZACAO) {
      concluirSessao(sessao);
    }
  }

  private void concluirSessao(SessaoEducativa sessao) {

    if (sessao.getStatus() == StatusSessaoEducativa.CONCLUIDA) {
      return;
    }

    sessao.setStatus(StatusSessaoEducativa.CONCLUIDA);
    sessao.setConcluidaEm(OffsetDateTime.now());

    if (!Boolean.TRUE.equals(sessao.getXpConcedido())) {
      sessao.setXpConcedido(true);

      movimentacaoXpService.registrar(
          sessao.getUsuario(), OrigemXp.EDUCACAO, sessao.getId(), XP_POR_SESSAO);
    }

    sessaoEducativaRepository.save(sessao);
  }

  private SessaoEducativaResponse montarResponse(SessaoEducativa sessao) {

    List<br.com.dario.dto.educacao.opcao.OpcaoEtapaApresentacaoResponse> opcoes = List.of();

    EtapaEducativa etapaAtual = sessao.getEtapaAtual();

    if (sessao.getStatus() == StatusSessaoEducativa.EM_ANDAMENTO
        && etapaAtual != null
        && etapaAtual.getTipo() == TipoEtapaEducativa.PERGUNTA) {

      opcoes = opcaoEtapaService.listarParaApresentacao(etapaAtual.getId());
    }

    return SessaoEducativaResponse.fromEntity(sessao, opcoes);
  }

  private void validarSessaoEmAndamento(SessaoEducativa sessao) {

    if (sessao.getStatus() != StatusSessaoEducativa.EM_ANDAMENTO) {
      throw new IllegalStateException("Esta sessão educativa já foi concluída.");
    }
  }

  private SessaoEducativa buscarSessaoDoUsuario(Integer sessaoId, UUID usuarioId) {

    return sessaoEducativaRepository
        .findByIdAndUsuario_Id(sessaoId, usuarioId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Sessão educativa não encontrada."));
  }

  private UUID obterUsuarioAutenticado(Authentication authentication) {

    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException("Usuário não autenticado.");
    }

    try {
      return UUID.fromString(authentication.getName());
    } catch (IllegalArgumentException exception) {
      throw new IllegalStateException(
          "Não foi possível identificar o usuário autenticado.", exception);
    }
  }
}
