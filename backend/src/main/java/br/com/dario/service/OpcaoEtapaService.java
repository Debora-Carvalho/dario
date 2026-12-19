package br.com.dario.service;

import br.com.dario.dto.educacao.opcao.AtualizarOpcaoEtapaParcialRequest;
import br.com.dario.dto.educacao.opcao.AtualizarOpcaoEtapaRequest;
import br.com.dario.dto.educacao.opcao.CriarOpcaoEtapaRequest;
import br.com.dario.dto.educacao.opcao.OpcaoEtapaApresentacaoResponse;
import br.com.dario.dto.educacao.opcao.OpcaoEtapaResponse;
import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.EtapaEducativa;
import br.com.dario.model.OpcaoEtapa;
import br.com.dario.repository.EtapaEducativaRepository;
import br.com.dario.repository.OpcaoEtapaRepository;
import br.com.dario.repository.RespostaEducativaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OpcaoEtapaService {

  private final OpcaoEtapaRepository opcaoEtapaRepository;
  private final EtapaEducativaRepository etapaEducativaRepository;
  private final RespostaEducativaRepository respostaEducativaRepository;

  @Transactional
  public OpcaoEtapaResponse criar(CriarOpcaoEtapaRequest request) {

    EtapaEducativa etapa = buscarEtapaPorId(request.etapaId());

    validarEtapaPergunta(etapa);

    OpcaoEtapa opcao =
        new OpcaoEtapa(etapa, request.texto(), request.correta(), request.explicacao(), null);

    if (request.proximaEtapaId() != null) {
      EtapaEducativa proximaEtapa = buscarProximaEtapa(request.proximaEtapaId(), etapa);

      validarProximaEtapa(etapa, proximaEtapa);
      opcao.definirProximaEtapa(proximaEtapa);
    }

    return OpcaoEtapaResponse.fromEntity(opcaoEtapaRepository.save(opcao));
  }

  public List<OpcaoEtapaResponse> listarPorEtapa(Integer etapaId) {

    EtapaEducativa etapa = buscarEtapaPorId(etapaId);

    validarEtapaPergunta(etapa);

    return opcaoEtapaRepository.findByEtapa_IdOrderByIdAsc(etapaId).stream()
        .map(OpcaoEtapaResponse::fromEntity)
        .toList();
  }

  public List<OpcaoEtapaApresentacaoResponse> listarParaApresentacao(Integer etapaId) {

    EtapaEducativa etapa = buscarEtapaPorId(etapaId);

    validarEtapaPergunta(etapa);

    return opcaoEtapaRepository.findByEtapa_IdOrderByIdAsc(etapaId).stream()
        .map(OpcaoEtapaApresentacaoResponse::fromEntity)
        .toList();
  }

  public OpcaoEtapaResponse buscarPorId(Integer id) {

    OpcaoEtapa opcao = buscarOpcaoPorId(id);

    return OpcaoEtapaResponse.fromEntity(opcao);
  }

  @Transactional
  public OpcaoEtapaResponse atualizar(Integer id, AtualizarOpcaoEtapaRequest request) {

    OpcaoEtapa opcao = buscarOpcaoPorId(id);

    opcao.setTexto(request.texto());
    opcao.setCorreta(request.correta());
    opcao.setExplicacao(request.explicacao());

    if (request.proximaEtapaId() != null) {
      EtapaEducativa proximaEtapa = buscarProximaEtapa(request.proximaEtapaId(), opcao.getEtapa());

      validarProximaEtapa(opcao.getEtapa(), proximaEtapa);
      opcao.definirProximaEtapa(proximaEtapa);
    } else {
      opcao.definirProximaEtapa(null);
    }

    return OpcaoEtapaResponse.fromEntity(opcaoEtapaRepository.save(opcao));
  }

  @Transactional
  public OpcaoEtapaResponse atualizarParcial(
      Integer id, AtualizarOpcaoEtapaParcialRequest request) {

    OpcaoEtapa opcao = buscarOpcaoPorId(id);

    if (request.isTextoEnviado()) {
      opcao.setTexto(request.getTexto());
    }

    if (request.isCorretaEnviada()) {
      opcao.setCorreta(request.getCorreta());
    }

    if (request.isExplicacaoEnviada()) {
      opcao.setExplicacao(request.getExplicacao());
    }

    if (request.isProximaEtapaEnviada()) {

      if (request.getProximaEtapaId() == null) {
        opcao.definirProximaEtapa(null);
      } else {
        EtapaEducativa proximaEtapa =
            buscarProximaEtapa(request.getProximaEtapaId(), opcao.getEtapa());

        validarProximaEtapa(opcao.getEtapa(), proximaEtapa);
        opcao.definirProximaEtapa(proximaEtapa);
      }
    }

    return OpcaoEtapaResponse.fromEntity(opcaoEtapaRepository.save(opcao));
  }

  @Transactional
  public void excluir(Integer id) {

    OpcaoEtapa opcao = buscarOpcaoPorId(id);

    if (respostaEducativaRepository.existsByOpcao_Id(id)) {
      throw new IllegalStateException(
          "Não é possível excluir esta opção porque ela já foi utilizada em respostas educativas.");
    }

    opcaoEtapaRepository.delete(opcao);
  }

  private void validarEtapaPergunta(EtapaEducativa etapa) {

    if (etapa.getTipo() != TipoEtapaEducativa.PERGUNTA) {
      throw new IllegalArgumentException("Somente etapas do tipo PERGUNTA podem possuir opções.");
    }
  }

  private void validarProximaEtapa(EtapaEducativa etapa, EtapaEducativa proximaEtapa) {

    if (proximaEtapa.getId().equals(etapa.getId())) {
      throw new IllegalArgumentException(
          "Uma opção não pode direcionar para a própria etapa da pergunta.");
    }
  }

  private EtapaEducativa buscarProximaEtapa(Integer proximaEtapaId, EtapaEducativa etapa) {

    return etapaEducativaRepository
        .findByIdAndConteudo_Id(proximaEtapaId, etapa.getConteudo().getId())
        .orElseThrow(
            () ->
                new RecursoNaoEncontradoException(
                    "Próxima etapa não encontrada neste conteúdo educativo."));
  }

  private EtapaEducativa buscarEtapaPorId(Integer id) {

    return etapaEducativaRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa educativa não encontrada."));
  }

  private OpcaoEtapa buscarOpcaoPorId(Integer id) {

    return opcaoEtapaRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Opção educativa não encontrada."));
  }
}
