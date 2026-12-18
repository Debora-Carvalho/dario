package br.com.dario.service;

import br.com.dario.dto.meditacao.AtualizarMeditacaoParcialRequest;
import br.com.dario.dto.meditacao.AtualizarMeditacaoRequest;
import br.com.dario.dto.meditacao.CriarMeditacaoRequest;
import br.com.dario.dto.meditacao.MeditacaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Meditacao;
import br.com.dario.repository.MeditacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MeditacaoService {

  private final MeditacaoRepository meditacaoRepository;

  public MeditacaoService(MeditacaoRepository meditacaoRepository) {
    this.meditacaoRepository = meditacaoRepository;
  }

  @Transactional
  public MeditacaoResponse criar(CriarMeditacaoRequest request) {
    Meditacao meditacao = new Meditacao();

    meditacao.setTitulo(request.getTitulo());
    meditacao.setDescricao(request.getDescricao());
    meditacao.setDuracaoMinutos(request.getDuracaoMinutos());
    meditacao.setInstrucao(request.getInstrucao());
    meditacao.setAtiva(request.getAtiva() != null ? request.getAtiva() : true);

    return toResponse(meditacaoRepository.save(meditacao));
  }

  @Transactional(readOnly = true)
  public List<MeditacaoResponse> listarTodas() {
    return meditacaoRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<MeditacaoResponse> listarAtivas() {
    return meditacaoRepository.findByAtivaTrue().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public MeditacaoResponse buscarPorId(Integer id) {
    return toResponse(buscarMeditacao(id));
  }

  @Transactional
  public MeditacaoResponse atualizar(Integer id, AtualizarMeditacaoRequest request) {

    Meditacao meditacao = buscarMeditacao(id);

    meditacao.setTitulo(request.getTitulo());
    meditacao.setDescricao(request.getDescricao());
    meditacao.setDuracaoMinutos(request.getDuracaoMinutos());
    meditacao.setInstrucao(request.getInstrucao());
    meditacao.setAtiva(request.getAtiva());

    return toResponse(meditacaoRepository.save(meditacao));
  }

  @Transactional
  public MeditacaoResponse atualizarParcial(Integer id, AtualizarMeditacaoParcialRequest request) {

    Meditacao meditacao = buscarMeditacao(id);

    if (request.isTituloPresente()) {
      meditacao.setTitulo(request.getTitulo());
    }

    if (request.isDescricaoPresente()) {
      meditacao.setDescricao(request.getDescricao());
    }

    if (request.isDuracaoMinutosPresente()) {
      meditacao.setDuracaoMinutos(request.getDuracaoMinutos());
    }

    if (request.isInstrucaoPresente()) {
      meditacao.setInstrucao(request.getInstrucao());
    }

    if (request.isAtivaPresente()) {
      meditacao.setAtiva(request.getAtiva());
    }

    return toResponse(meditacaoRepository.save(meditacao));
  }

  @Transactional
  public void excluir(Integer id) {
    Meditacao meditacao = buscarMeditacao(id);
    meditacao.setAtiva(false);
    meditacaoRepository.save(meditacao);
  }

  private Meditacao buscarMeditacao(Integer id) {
    return meditacaoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Meditação não encontrada."));
  }

  private MeditacaoResponse toResponse(Meditacao meditacao) {
    return new MeditacaoResponse(
        meditacao.getId(),
        meditacao.getTitulo(),
        meditacao.getDescricao(),
        meditacao.getDuracaoMinutos(),
        meditacao.getInstrucao(),
        meditacao.getAtiva());
  }
}
