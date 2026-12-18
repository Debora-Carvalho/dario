package br.com.dario.service;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Missao;
import br.com.dario.repository.MissaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MissaoService {

  private final MissaoRepository missaoRepository;

  public MissaoService(MissaoRepository missaoRepository) {
    this.missaoRepository = missaoRepository;
  }

  @Transactional
  public MissaoResponse criar(CriarMissaoRequest request) {
    Missao missao =
        new Missao(request.titulo(), request.descricao(), request.categoria(), request.xp());

    if (request.disponivel() != null) {
      missao.setDisponivel(request.disponivel());
    }

    return MissaoResponse.fromEntity(missaoRepository.save(missao));
  }

  @Transactional(readOnly = true)
  public List<MissaoResponse> listarTodas() {
    return missaoRepository.findAll().stream().map(MissaoResponse::fromEntity).toList();
  }

  @Transactional(readOnly = true)
  public MissaoResponse buscarPorId(Integer id) {
    return MissaoResponse.fromEntity(buscarEntidadePorId(id));
  }

  @Transactional
  public MissaoResponse atualizar(Integer id, AtualizarMissaoRequest request) {
    Missao missao = buscarEntidadePorId(id);

    missao.setTitulo(request.titulo());
    missao.setDescricao(request.descricao());
    missao.setCategoria(request.categoria());
    missao.setXp(request.xp());
    missao.setDisponivel(request.disponivel());

    return MissaoResponse.fromEntity(missaoRepository.save(missao));
  }

  @Transactional
  public MissaoResponse atualizarParcial(Integer id, AtualizarMissaoParcialRequest request) {
    Missao missao = buscarEntidadePorId(id);

    if (request.isTituloEnviado()) {
      missao.setTitulo(request.getTitulo());
    }

    if (request.isDescricaoEnviada()) {
      missao.setDescricao(request.getDescricao());
    }

    if (request.isCategoriaEnviada()) {
      missao.setCategoria(request.getCategoria());
    }

    if (request.isXpEnviado()) {
      missao.setXp(request.getXp());
    }

    if (request.isDisponivelEnviado()) {
      missao.setDisponivel(request.getDisponivel());
    }

    return MissaoResponse.fromEntity(missaoRepository.save(missao));
  }

  @Transactional
  public void excluir(Integer id) {
    Missao missao = buscarEntidadePorId(id);

    missao.setDisponivel(false);

    missaoRepository.save(missao);
  }

  private Missao buscarEntidadePorId(Integer id) {
    return missaoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Missão não encontrada."));
  }
}
