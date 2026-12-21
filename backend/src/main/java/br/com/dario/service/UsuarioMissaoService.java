package br.com.dario.service;

import br.com.dario.dto.missao.AtualizarStatusMissaoRequest;
import br.com.dario.dto.missao.UsuarioMissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.OrigemXp;
import br.com.dario.enums.StatusMissao;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Missao;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioMissao;
import br.com.dario.repository.MissaoRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioMissaoService {

  private final UsuarioMissaoRepository usuarioMissaoRepository;
  private final MissaoRepository missaoRepository;
  private final UsuarioRepository usuarioRepository;
  private final MovimentacaoXpService movimentacaoXpService;
  private final UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  public UsuarioMissaoService(
      UsuarioMissaoRepository usuarioMissaoRepository,
      MissaoRepository missaoRepository,
      UsuarioRepository usuarioRepository,
      MovimentacaoXpService movimentacaoXpService,
      UsuarioDiaAtividadeService usuarioDiaAtividadeService) {
    this.usuarioMissaoRepository = usuarioMissaoRepository;
    this.missaoRepository = missaoRepository;
    this.usuarioRepository = usuarioRepository;
    this.movimentacaoXpService = movimentacaoXpService;
    this.usuarioDiaAtividadeService = usuarioDiaAtividadeService;
  }

  @Transactional
  public List<UsuarioMissaoResponse> buscarMissoesDoDia(UUID usuarioId) {
    LocalDate hoje = LocalDate.now();

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    List<UsuarioMissao> atribuicoes =
        usuarioMissaoRepository.findByUsuarioIdAndDataAtribuicao(usuarioId, hoje);

    Set<CategoriaMissao> categoriasAtribuidas = EnumSet.noneOf(CategoriaMissao.class);

    for (UsuarioMissao atribuicao : atribuicoes) {
      categoriasAtribuidas.add(atribuicao.getMissao().getCategoria());
    }

    List<UsuarioMissao> novasAtribuicoes = new ArrayList<>();

    for (CategoriaMissao categoria : CategoriaMissao.values()) {

      if (categoriasAtribuidas.contains(categoria)) {
        continue;
      }

      List<Missao> disponiveis =
          missaoRepository.buscarDisponiveisPorCategoriaEUsuario(categoria, usuarioId);

      if (disponiveis.isEmpty()) {
        throw new IllegalStateException(
            "Não existem missões disponíveis para a categoria: " + categoria);
      }

      int indice = ThreadLocalRandom.current().nextInt(disponiveis.size());

      Missao missaoSelecionada = disponiveis.get(indice);

      UsuarioMissao usuarioMissao = new UsuarioMissao(usuario, missaoSelecionada);

      novasAtribuicoes.add(usuarioMissao);
    }

    if (!novasAtribuicoes.isEmpty()) {
      atribuicoes.addAll(usuarioMissaoRepository.saveAll(novasAtribuicoes));
    }

    return atribuicoes.stream().map(UsuarioMissaoResponse::fromEntity).toList();
  }

  @Transactional
  public UsuarioMissaoResponse atualizarStatus(
      UUID usuarioId, Integer atribuicaoId, AtualizarStatusMissaoRequest request) {

    UsuarioMissao usuarioMissao =
        usuarioMissaoRepository
            .findByIdAndUsuarioId(atribuicaoId, usuarioId)
            .orElseThrow(
                () -> new RecursoNaoEncontradoException("Atribuição de missão não encontrada."));

    StatusMissao statusAtual = usuarioMissao.getStatus();
    StatusMissao novoStatus = request.status();

    if (statusAtual == novoStatus) {
      return UsuarioMissaoResponse.fromEntity(usuarioMissao);
    }

    if (statusAtual == StatusMissao.CONCLUIDA && novoStatus != StatusMissao.PENDENTE) {
      throw new IllegalStateException(
          "Uma missão concluída só pode voltar para o status pendente.");
    }

    if (statusAtual == StatusMissao.CONCLUIDA && novoStatus == StatusMissao.PENDENTE) {
      movimentacaoXpService.desativar(
          usuarioMissao.getUsuario(), OrigemXp.MISSAO, usuarioMissao.getId());
    }

    usuarioMissao.setStatus(novoStatus);

    UsuarioMissao atualizada = usuarioMissaoRepository.save(usuarioMissao);

    if (novoStatus == StatusMissao.CONCLUIDA) {
      movimentacaoXpService.registrar(
          atualizada.getUsuario(),
          OrigemXp.MISSAO,
          atualizada.getId(),
          atualizada.getMissao().getXp());

      usuarioDiaAtividadeService.registrarDiaAtivo(usuarioId);
    }

    return UsuarioMissaoResponse.fromEntity(atualizada);
  }
}
