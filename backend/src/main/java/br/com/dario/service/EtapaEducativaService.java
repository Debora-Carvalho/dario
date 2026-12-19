package br.com.dario.service;

import br.com.dario.dto.educacao.etapa.AtualizarEtapaEducativaParcialRequest;
import br.com.dario.dto.educacao.etapa.AtualizarEtapaEducativaRequest;
import br.com.dario.dto.educacao.etapa.CriarEtapaEducativaRequest;
import br.com.dario.dto.educacao.etapa.EtapaEducativaResponse;
import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.exception.RecursoDuplicadoException;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.ConteudoEducativo;
import br.com.dario.model.EtapaEducativa;
import br.com.dario.repository.ConteudoEducativoRepository;
import br.com.dario.repository.EtapaEducativaRepository;
import br.com.dario.repository.OpcaoEtapaRepository;
import br.com.dario.repository.RespostaEducativaRepository;
import br.com.dario.repository.SessaoEducativaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EtapaEducativaService {

  private final EtapaEducativaRepository etapaEducativaRepository;
  private final ConteudoEducativoRepository conteudoEducativoRepository;
  private final OpcaoEtapaRepository opcaoEtapaRepository;
  private final SessaoEducativaRepository sessaoEducativaRepository;
  private final RespostaEducativaRepository respostaEducativaRepository;

  @Transactional
  public EtapaEducativaResponse criar(CriarEtapaEducativaRequest request) {

    ConteudoEducativo conteudo = buscarConteudoPorId(request.conteudoId());

    validarOrdemDisponivel(conteudo.getId(), request.ordem());

    EtapaEducativa etapa =
        new EtapaEducativa(conteudo, request.tipo(), request.texto(), request.ordem());

    if (request.proximaEtapaId() != null) {
      EtapaEducativa proximaEtapa = buscarProximaEtapa(request.proximaEtapaId(), conteudo.getId());

      validarProximaEtapa(etapa, proximaEtapa, request.tipo());

      etapa.definirProximaEtapa(proximaEtapa);
    }

    return EtapaEducativaResponse.fromEntity(etapaEducativaRepository.save(etapa));
  }

  public List<EtapaEducativaResponse> listarPorConteudo(Integer conteudoId) {

    buscarConteudoPorId(conteudoId);

    return etapaEducativaRepository.findByConteudo_IdOrderByOrdemAsc(conteudoId).stream()
        .map(EtapaEducativaResponse::fromEntity)
        .toList();
  }

  public EtapaEducativaResponse buscarPorId(Integer id) {

    EtapaEducativa etapa = buscarEtapaPorId(id);

    return EtapaEducativaResponse.fromEntity(etapa);
  }

  @Transactional
  public EtapaEducativaResponse atualizar(Integer id, AtualizarEtapaEducativaRequest request) {

    EtapaEducativa etapa = buscarEtapaPorId(id);

    validarOrdemDisponivel(etapa.getConteudo().getId(), request.ordem(), etapa.getId());

    etapa.setTipo(request.tipo());
    etapa.setTexto(request.texto());
    etapa.setOrdem(request.ordem());

    if (request.proximaEtapaId() != null) {
      EtapaEducativa proximaEtapa =
          buscarProximaEtapa(request.proximaEtapaId(), etapa.getConteudo().getId());

      validarProximaEtapa(etapa, proximaEtapa, request.tipo());

      etapa.definirProximaEtapa(proximaEtapa);
    } else {
      validarProximaEtapa(etapa, null, request.tipo());
      etapa.definirProximaEtapa(null);
    }

    return EtapaEducativaResponse.fromEntity(etapaEducativaRepository.save(etapa));
  }

  @Transactional
  public EtapaEducativaResponse atualizarParcial(
      Integer id, AtualizarEtapaEducativaParcialRequest request) {

    EtapaEducativa etapa = buscarEtapaPorId(id);

    TipoEtapaEducativa novoTipo = request.isTipoEnviado() ? request.getTipo() : etapa.getTipo();

    if (request.isTextoEnviado()) {
      etapa.setTexto(request.getTexto());
    }

    if (request.isOrdemEnviada()) {
      validarOrdemDisponivel(etapa.getConteudo().getId(), request.getOrdem(), etapa.getId());

      etapa.setOrdem(request.getOrdem());
    }

    if (request.isProximaEtapaEnviada()) {

      if (request.getProximaEtapaId() == null) {
        etapa.definirProximaEtapa(null);
      } else {
        EtapaEducativa proximaEtapa =
            buscarProximaEtapa(request.getProximaEtapaId(), etapa.getConteudo().getId());

        validarProximaEtapa(etapa, proximaEtapa, novoTipo);

        etapa.definirProximaEtapa(proximaEtapa);
      }
    }

    validarProximaEtapa(etapa, etapa.getProximaEtapa(), novoTipo);

    etapa.setTipo(novoTipo);

    return EtapaEducativaResponse.fromEntity(etapaEducativaRepository.save(etapa));
  }

  @Transactional
  public void excluir(Integer id) {

    EtapaEducativa etapa = buscarEtapaPorId(id);

    validarSePodeExcluir(etapa);

    etapaEducativaRepository.delete(etapa);
  }

  private void validarSePodeExcluir(EtapaEducativa etapa) {

    Integer etapaId = etapa.getId();

    boolean possuiDependencias =
        etapaEducativaRepository.existsByProximaEtapaId(etapaId)
            || opcaoEtapaRepository.existsByEtapa_Id(etapaId)
            || opcaoEtapaRepository.existsByProximaEtapaId(etapaId)
            || sessaoEducativaRepository.existsByEtapaAtual_Id(etapaId)
            || respostaEducativaRepository.existsByEtapa_Id(etapaId);

    if (possuiDependencias) {
      throw new IllegalStateException(
          "Não é possível excluir a etapa porque ela possui registros relacionados.");
    }
  }

  private void validarProximaEtapa(
      EtapaEducativa etapa, EtapaEducativa proximaEtapa, TipoEtapaEducativa tipo) {

    if (tipo == TipoEtapaEducativa.FINALIZACAO && proximaEtapa != null) {
      throw new IllegalArgumentException(
          "Uma etapa de finalização não pode possuir próxima etapa.");
    }

    if (proximaEtapa != null && proximaEtapa.getId().equals(etapa.getId())) {
      throw new IllegalArgumentException("Uma etapa não pode apontar para si mesma.");
    }
  }

  private void validarOrdemDisponivel(Integer conteudoId, Integer ordem) {

    if (etapaEducativaRepository.existsByConteudo_IdAndOrdem(conteudoId, ordem)) {
      throw new RecursoDuplicadoException(
          "Já existe uma etapa com essa ordem neste conteúdo educativo.");
    }
  }

  private void validarOrdemDisponivel(Integer conteudoId, Integer ordem, Integer etapaId) {

    if (etapaEducativaRepository.existsByConteudo_IdAndOrdemAndIdNot(conteudoId, ordem, etapaId)) {
      throw new RecursoDuplicadoException(
          "Já existe outra etapa com essa ordem neste conteúdo educativo.");
    }
  }

  private ConteudoEducativo buscarConteudoPorId(Integer id) {

    return conteudoEducativoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Conteúdo educativo não encontrado."));
  }

  private EtapaEducativa buscarEtapaPorId(Integer id) {

    return etapaEducativaRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa educativa não encontrada."));
  }

  private EtapaEducativa buscarProximaEtapa(Integer etapaId, Integer conteudoId) {

    return etapaEducativaRepository
        .findByIdAndConteudo_Id(etapaId, conteudoId)
        .orElseThrow(
            () ->
                new RecursoNaoEncontradoException(
                    "Próxima etapa não encontrada neste conteúdo educativo."));
  }
}
