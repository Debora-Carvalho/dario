package br.com.dario.service;

import br.com.dario.dto.exercicio.AtualizarExercicioParcialRequest;
import br.com.dario.dto.exercicio.AtualizarExercicioRequest;
import br.com.dario.dto.exercicio.CriarExercicioRequest;
import br.com.dario.dto.exercicio.ExercicioResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Exercicio;
import br.com.dario.model.Usuario;
import br.com.dario.repository.ExercicioRepository;
import br.com.dario.repository.UsuarioRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExercicioService {

  private final ExercicioRepository exercicioRepository;
  private final UsuarioRepository usuarioRepository;

  public ExercicioService(
      ExercicioRepository exercicioRepository, UsuarioRepository usuarioRepository) {
    this.exercicioRepository = exercicioRepository;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public ExercicioResponse criar(UUID usuarioId, CriarExercicioRequest request) {

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    Exercicio exercicio =
        new Exercicio(
            usuario,
            request.nome(),
            request.descricao(),
            request.categoria(),
            request.duracaoMinutos(),
            request.dificuldade(),
            request.materiais(),
            request.regiaoCorporal(),
            request.videoUrl(),
            request.visibilidade());

    return toResponse(exercicioRepository.save(exercicio));
  }

  @Transactional(readOnly = true)
  public List<ExercicioResponse> listarDisponiveis(UUID usuarioId) {

    Map<Integer, Exercicio> exercicios = new LinkedHashMap<>();

    exercicioRepository
        .findByVisibilidadeAndAtivoTrue("PUBLICO")
        .forEach(exercicio -> exercicios.put(exercicio.getId(), exercicio));

    exercicioRepository
        .findByUsuarioIdAndAtivoTrue(usuarioId)
        .forEach(exercicio -> exercicios.put(exercicio.getId(), exercicio));

    return exercicios.values().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public ExercicioResponse buscarPorId(Integer id, UUID usuarioId) {

    Exercicio exercicio =
        exercicioRepository
            .findByIdAndAtivoTrue(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Exercício não encontrado."));

    boolean publico = "PUBLICO".equals(exercicio.getVisibilidade());

    boolean proprietario =
        exercicio.getUsuario() != null && exercicio.getUsuario().getId().equals(usuarioId);

    if (!publico && !proprietario) {
      throw new RecursoNaoEncontradoException("Exercício não encontrado.");
    }

    return toResponse(exercicio);
  }

  @Transactional
  public ExercicioResponse atualizar(
      Integer id, UUID usuarioId, AtualizarExercicioRequest request) {

    Exercicio exercicio = buscarExercicioDoUsuario(id, usuarioId);

    exercicio.setNome(request.nome());
    exercicio.setDescricao(request.descricao());
    exercicio.setCategoria(request.categoria());
    exercicio.setDuracaoMinutos(request.duracaoMinutos());
    exercicio.setDificuldade(request.dificuldade());
    exercicio.setMateriais(request.materiais());
    exercicio.setRegiaoCorporal(request.regiaoCorporal());
    exercicio.setVideoUrl(request.videoUrl());
    exercicio.setVisibilidade(request.visibilidade());

    return toResponse(exercicioRepository.save(exercicio));
  }

  @Transactional
  public ExercicioResponse atualizarParcial(
      Integer id, UUID usuarioId, AtualizarExercicioParcialRequest request) {

    Exercicio exercicio = buscarExercicioDoUsuario(id, usuarioId);

    if (request.isNomePresente()) {
      exercicio.setNome(request.getNome());
    }

    if (request.isDescricaoPresente()) {
      exercicio.setDescricao(request.getDescricao());
    }

    if (request.isCategoriaPresente()) {
      exercicio.setCategoria(request.getCategoria());
    }

    if (request.isDuracaoMinutosPresente()) {
      exercicio.setDuracaoMinutos(request.getDuracaoMinutos());
    }

    if (request.isDificuldadePresente()) {
      exercicio.setDificuldade(request.getDificuldade());
    }

    if (request.isMateriaisPresente()) {
      exercicio.setMateriais(request.getMateriais());
    }

    if (request.isRegiaoCorporalPresente()) {
      exercicio.setRegiaoCorporal(request.getRegiaoCorporal());
    }

    if (request.isVideoUrlPresente()) {
      exercicio.setVideoUrl(request.getVideoUrl());
    }

    if (request.isVisibilidadePresente()) {
      exercicio.setVisibilidade(request.getVisibilidade());
    }

    return toResponse(exercicioRepository.save(exercicio));
  }

  @Transactional
  public void excluir(Integer id, UUID usuarioId) {

    Exercicio exercicio = buscarExercicioDoUsuario(id, usuarioId);

    exercicio.setAtivo(false);

    exercicioRepository.save(exercicio);
  }

  private Exercicio buscarExercicioDoUsuario(Integer id, UUID usuarioId) {

    return exercicioRepository
        .findByIdAndUsuarioIdAndAtivoTrue(id, usuarioId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Exercício não encontrado."));
  }

  private ExercicioResponse toResponse(Exercicio exercicio) {

    UUID usuarioId = exercicio.getUsuario() != null ? exercicio.getUsuario().getId() : null;

    boolean oficial = exercicio.getUsuario() == null;

    return new ExercicioResponse(
        exercicio.getId(),
        usuarioId,
        exercicio.getNome(),
        exercicio.getDescricao(),
        exercicio.getCategoria(),
        exercicio.getDuracaoMinutos(),
        exercicio.getDificuldade(),
        exercicio.getMateriais(),
        exercicio.getRegiaoCorporal(),
        exercicio.getVideoUrl(),
        exercicio.getVisibilidade(),
        exercicio.getAtivo(),
        oficial);
  }
}
