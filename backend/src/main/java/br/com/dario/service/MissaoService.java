package br.com.dario.service;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Missao;
import br.com.dario.model.Usuario;
import br.com.dario.repository.MissaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MissaoService {

  private final MissaoRepository missaoRepository;
  private final UsuarioRepository usuarioRepository;

  public MissaoService(MissaoRepository missaoRepository, UsuarioRepository usuarioRepository) {
    this.missaoRepository = missaoRepository;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public MissaoResponse criar(CriarMissaoRequest request, UUID usuarioId, boolean administrador) {

    Missao missao =
        new Missao(request.titulo(), request.descricao(), request.categoria(), request.xp());

    if (request.disponivel() != null) {
      missao.setDisponivel(request.disponivel());
    }

    if (!administrador) {
      Usuario usuario = buscarUsuario(usuarioId);
      missao.setUsuario(usuario);
    }

    return MissaoResponse.fromEntity(missaoRepository.save(missao));
  }

  @Transactional(readOnly = true)
  public List<MissaoResponse> listarTodas(UUID usuarioId, boolean administrador) {

    List<Missao> missoes =
        administrador
            ? missaoRepository.findAll()
            : missaoRepository.buscarVisiveisParaUsuario(usuarioId);

    return missoes.stream().map(MissaoResponse::fromEntity).toList();
  }

  @Transactional(readOnly = true)
  public MissaoResponse buscarPorId(Integer id, UUID usuarioId, boolean administrador) {

    Missao missao = buscarEntidadePorId(id);
    validarAcesso(missao, usuarioId, administrador);

    return MissaoResponse.fromEntity(missao);
  }

  @Transactional
  public MissaoResponse atualizar(
      Integer id, AtualizarMissaoRequest request, UUID usuarioId, boolean administrador) {

    Missao missao = buscarEntidadePorId(id);
    validarPropriedade(missao, usuarioId, administrador);

    missao.setTitulo(request.titulo());
    missao.setDescricao(request.descricao());
    missao.setCategoria(request.categoria());
    missao.setXp(request.xp());
    missao.setDisponivel(request.disponivel());

    return MissaoResponse.fromEntity(missaoRepository.save(missao));
  }

  @Transactional
  public MissaoResponse atualizarParcial(
      Integer id, AtualizarMissaoParcialRequest request, UUID usuarioId, boolean administrador) {

    Missao missao = buscarEntidadePorId(id);
    validarPropriedade(missao, usuarioId, administrador);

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
  public void excluir(Integer id, UUID usuarioId, boolean administrador) {

    Missao missao = buscarEntidadePorId(id);
    validarPropriedade(missao, usuarioId, administrador);

    missao.setDisponivel(false);

    missaoRepository.save(missao);
  }

  private Missao buscarEntidadePorId(Integer id) {
    return missaoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Missão não encontrada."));
  }

  private Usuario buscarUsuario(UUID usuarioId) {
    return usuarioRepository
        .findById(usuarioId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
  }

  private void validarAcesso(Missao missao, UUID usuarioId, boolean administrador) {
    if (administrador) {
      return;
    }

    if (missao.getUsuario() != null && !missao.getUsuario().getId().equals(usuarioId)) {
      throw new AccessDeniedException("Você não tem permissão para acessar esta missão.");
    }
  }

  private void validarPropriedade(Missao missao, UUID usuarioId, boolean administrador) {
    if (administrador) {
      return;
    }

    if (missao.getUsuario() == null || !missao.getUsuario().getId().equals(usuarioId)) {
      throw new AccessDeniedException("Você não tem permissão para modificar esta missão.");
    }
  }
}
