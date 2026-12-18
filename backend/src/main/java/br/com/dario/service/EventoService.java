package br.com.dario.service;

import br.com.dario.dto.evento.AtualizarEventoParcialRequest;
import br.com.dario.dto.evento.AtualizarEventoRequest;
import br.com.dario.dto.evento.CriarEventoRequest;
import br.com.dario.dto.evento.EventoResponse;
import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Evento;
import br.com.dario.model.Usuario;
import br.com.dario.repository.EventoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EventoService {

  private final EventoRepository eventoRepository;
  private final UsuarioRepository usuarioRepository;

  public EventoService(EventoRepository eventoRepository, UsuarioRepository usuarioRepository) {
    this.eventoRepository = eventoRepository;
    this.usuarioRepository = usuarioRepository;
  }

  public EventoResponse criar(UUID usuarioId, CriarEventoRequest request) {
    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    Evento evento =
        new Evento(
            usuario,
            request.getTitulo(),
            request.getDescricao(),
            request.getCategoria(),
            request.getData(),
            request.getHorario(),
            request.getLocalEvento(),
            request.getVisibilidade());

    return toResponse(eventoRepository.save(evento));
  }

  @Transactional(readOnly = true)
  public List<EventoResponse> listarPorUsuario(UUID usuarioId) {
    return eventoRepository.findByUsuarioIdAndAtivoTrue(usuarioId).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<EventoResponse> listarPublicos() {
    return eventoRepository.findByVisibilidadeAndAtivoTrue(VisibilidadeEvento.PUBLICO).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public EventoResponse buscarPorId(Integer id, UUID usuarioId) {
    Evento evento = buscarAtivo(id);

    boolean proprietario = evento.getUsuario().getId().equals(usuarioId);
    boolean publico = evento.getVisibilidade() == VisibilidadeEvento.PUBLICO;

    if (!proprietario && !publico) {
      throw new RecursoNaoEncontradoException("Evento não encontrado.");
    }

    return toResponse(evento);
  }

  @Transactional(readOnly = true)
  public List<EventoResponse> listarPorPeriodo(UUID usuarioId, LocalDate inicio, LocalDate fim) {

    validarPeriodo(inicio, fim);

    List<Evento> proprios =
        eventoRepository.findByUsuarioIdAndAtivoTrueAndDataBetween(usuarioId, inicio, fim);

    List<Evento> publicos =
        eventoRepository.findByVisibilidadeAndAtivoTrueAndDataBetween(
            VisibilidadeEvento.PUBLICO, inicio, fim);

    return combinarEventos(proprios, publicos);
  }

  @Transactional(readOnly = true)
  public List<EventoResponse> listarPorCategoria(UUID usuarioId, CategoriaEvento categoria) {

    List<Evento> proprios =
        eventoRepository.findByUsuarioIdAndAtivoTrueAndCategoria(usuarioId, categoria);

    List<Evento> publicos =
        eventoRepository.findByVisibilidadeAndAtivoTrue(VisibilidadeEvento.PUBLICO);

    return combinarEventos(
        proprios, publicos.stream().filter(evento -> evento.getCategoria() == categoria).toList());
  }

  @Transactional(readOnly = true)
  public List<EventoResponse> listarPorPeriodoECategoria(
      UUID usuarioId, LocalDate inicio, LocalDate fim, CategoriaEvento categoria) {

    validarPeriodo(inicio, fim);

    List<Evento> proprios =
        eventoRepository.findByUsuarioIdAndAtivoTrueAndCategoriaAndDataBetween(
            usuarioId, categoria, inicio, fim);

    List<Evento> publicos =
        eventoRepository.findByVisibilidadeAndAtivoTrueAndDataBetween(
            VisibilidadeEvento.PUBLICO, inicio, fim);

    return combinarEventos(
        proprios, publicos.stream().filter(evento -> evento.getCategoria() == categoria).toList());
  }

  public EventoResponse atualizar(Integer id, UUID usuarioId, AtualizarEventoRequest request) {

    Evento evento = buscarDoProprietario(id, usuarioId);

    evento.setTitulo(request.getTitulo());
    evento.setDescricao(request.getDescricao());
    evento.setCategoria(request.getCategoria());
    evento.setData(request.getData());
    evento.setHorario(request.getHorario());
    evento.setLocalEvento(request.getLocalEvento());
    evento.setVisibilidade(request.getVisibilidade());

    return toResponse(eventoRepository.save(evento));
  }

  public EventoResponse atualizarParcialmente(
      Integer id, UUID usuarioId, AtualizarEventoParcialRequest request) {

    Evento evento = buscarDoProprietario(id, usuarioId);

    if (request.getTitulo() != null) {
      evento.setTitulo(request.getTitulo());
    }

    if (request.getDescricao() != null) {
      evento.setDescricao(request.getDescricao());
    }

    if (request.getCategoria() != null) {
      evento.setCategoria(request.getCategoria());
    }

    if (request.getData() != null) {
      evento.setData(request.getData());
    }

    if (request.getHorario() != null) {
      evento.setHorario(request.getHorario());
    }

    if (request.getLocalEvento() != null) {
      evento.setLocalEvento(request.getLocalEvento());
    }

    if (request.getVisibilidade() != null) {
      evento.setVisibilidade(request.getVisibilidade());
    }

    return toResponse(eventoRepository.save(evento));
  }

  public void excluir(Integer id, UUID usuarioId) {
    Evento evento = buscarDoProprietario(id, usuarioId);
    evento.setAtivo(false);
    eventoRepository.save(evento);
  }

  private Evento buscarAtivo(Integer id) {
    Evento evento =
        eventoRepository
            .findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));

    if (!Boolean.TRUE.equals(evento.getAtivo())) {
      throw new RecursoNaoEncontradoException("Evento não encontrado.");
    }

    return evento;
  }

  private Evento buscarDoProprietario(Integer id, UUID usuarioId) {
    Evento evento = buscarAtivo(id);

    if (!evento.getUsuario().getId().equals(usuarioId)) {
      throw new RecursoNaoEncontradoException("Evento não encontrado.");
    }

    return evento;
  }

  private List<EventoResponse> combinarEventos(List<Evento> proprios, List<Evento> publicos) {

    LinkedHashMap<Integer, Evento> eventos = new LinkedHashMap<>();

    proprios.forEach(evento -> eventos.put(evento.getId(), evento));
    publicos.forEach(evento -> eventos.put(evento.getId(), evento));

    return eventos.values().stream().map(this::toResponse).toList();
  }

  private void validarPeriodo(LocalDate inicio, LocalDate fim) {
    if (inicio == null || fim == null || inicio.isAfter(fim)) {
      throw new IllegalArgumentException("O período informado é inválido.");
    }
  }

  private EventoResponse toResponse(Evento evento) {
    return new EventoResponse(
        evento.getId(),
        evento.getUsuario().getId(),
        evento.getTitulo(),
        evento.getDescricao(),
        evento.getCategoria(),
        evento.getData(),
        evento.getHorario(),
        evento.getLocalEvento(),
        evento.getVisibilidade(),
        evento.getAtivo());
  }
}
