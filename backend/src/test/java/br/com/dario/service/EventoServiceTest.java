package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

  @Mock private EventoRepository eventoRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @InjectMocks private EventoService eventoService;

  private final UUID usuarioId = UUID.randomUUID();
  private final UUID outroUsuarioId = UUID.randomUUID();

  private Usuario criarUsuario(UUID id) {
    Usuario usuario =
        new Usuario("Usuário Teste", "teste@email.com", "senha", LocalDate.of(2000, 1, 1));
    usuario.setId(id);
    return usuario;
  }

  private Evento criarEvento(Integer id, Usuario usuario, VisibilidadeEvento visibilidade) {
    Evento evento =
        new Evento(
            usuario,
            "Caminhada no parque",
            "Atividade física ao ar livre.",
            CategoriaEvento.ATIVIDADE_FISICA,
            LocalDate.of(2026, 12, 20),
            LocalTime.of(8, 0),
            "Parque Central",
            visibilidade);
    evento.setId(id);
    return evento;
  }

  private CriarEventoRequest criarRequest() {
    CriarEventoRequest request = new CriarEventoRequest();
    request.setTitulo("Caminhada no parque");
    request.setDescricao("Atividade física ao ar livre.");
    request.setCategoria(CategoriaEvento.ATIVIDADE_FISICA);
    request.setData(LocalDate.of(2026, 12, 20));
    request.setHorario(LocalTime.of(8, 0));
    request.setLocalEvento("Parque Central");
    request.setVisibilidade(VisibilidadeEvento.PUBLICO);
    return request;
  }

  @Test
  void deveCriarEvento() {
    Usuario usuario = criarUsuario(usuarioId);
    CriarEventoRequest request = criarRequest();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(eventoRepository.save(any(Evento.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EventoResponse response = eventoService.criar(usuarioId, request);

    assertNotNull(response);
    assertEquals(usuarioId, response.getUsuarioId());
    assertEquals("Caminhada no parque", response.getTitulo());
    assertEquals(CategoriaEvento.ATIVIDADE_FISICA, response.getCategoria());
    assertEquals(VisibilidadeEvento.PUBLICO, response.getVisibilidade());
    assertTrue(response.getAtivo());

    verify(usuarioRepository).findById(usuarioId);
    verify(eventoRepository).save(any(Evento.class));
  }

  @Test
  void naoDeveCriarEventoQuandoUsuarioNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> eventoService.criar(usuarioId, criarRequest()));

    verify(eventoRepository, never()).save(any(Evento.class));
  }

  @Test
  void deveListarEventosDoUsuario() {
    Usuario usuario = criarUsuario(usuarioId);
    Evento evento = criarEvento(1, usuario, VisibilidadeEvento.PRIVADO);

    when(eventoRepository.findByUsuarioIdAndAtivoTrue(usuarioId)).thenReturn(List.of(evento));

    List<EventoResponse> response = eventoService.listarPorUsuario(usuarioId);

    assertEquals(1, response.size());
    assertEquals("Caminhada no parque", response.get(0).getTitulo());

    verify(eventoRepository).findByUsuarioIdAndAtivoTrue(usuarioId);
  }

  @Test
  void deveRetornarListaVaziaQuandoUsuarioNaoPossuirEventos() {
    when(eventoRepository.findByUsuarioIdAndAtivoTrue(usuarioId)).thenReturn(List.of());

    List<EventoResponse> response = eventoService.listarPorUsuario(usuarioId);

    assertTrue(response.isEmpty());

    verify(eventoRepository).findByUsuarioIdAndAtivoTrue(usuarioId);
  }

  @Test
  void deveListarEventosPublicos() {
    Evento evento = criarEvento(1, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findByVisibilidadeAndAtivoTrue(VisibilidadeEvento.PUBLICO))
        .thenReturn(List.of(evento));

    List<EventoResponse> response = eventoService.listarPublicos();

    assertEquals(1, response.size());
    assertEquals(VisibilidadeEvento.PUBLICO, response.get(0).getVisibilidade());

    verify(eventoRepository).findByVisibilidadeAndAtivoTrue(VisibilidadeEvento.PUBLICO);
  }

  @Test
  void deveBuscarEventoDoProprioUsuario() {
    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    EventoResponse response = eventoService.buscarPorId(1, usuarioId);

    assertEquals(1, response.getId());
    assertEquals("Caminhada no parque", response.getTitulo());

    verify(eventoRepository).findById(1);
  }

  @Test
  void devePermitirBuscarEventoPublicoDeOutroUsuario() {
    Evento evento = criarEvento(1, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    EventoResponse response = eventoService.buscarPorId(1, usuarioId);

    assertEquals(1, response.getId());
    assertEquals(VisibilidadeEvento.PUBLICO, response.getVisibilidade());
  }

  @Test
  void naoDevePermitirBuscarEventoPrivadoDeOutroUsuario() {
    Evento evento = criarEvento(1, criarUsuario(outroUsuarioId), VisibilidadeEvento.PRIVADO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    assertThrows(
        RecursoNaoEncontradoException.class, () -> eventoService.buscarPorId(1, usuarioId));
  }

  @Test
  void naoDeveBuscarEventoInexistente() {
    when(eventoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> eventoService.buscarPorId(99, usuarioId));
  }

  @Test
  void naoDeveBuscarEventoInativo() {
    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PUBLICO);
    evento.setAtivo(false);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    assertThrows(
        RecursoNaoEncontradoException.class, () -> eventoService.buscarPorId(1, usuarioId));
  }

  @Test
  void deveListarEventosPorPeriodoCombinandoPropriosEPublicos() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 31);

    Evento proprio = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);
    Evento publico = criarEvento(2, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findByUsuarioIdAndAtivoTrueAndDataBetween(usuarioId, inicio, fim))
        .thenReturn(List.of(proprio));
    when(eventoRepository.findByVisibilidadeAndAtivoTrueAndDataBetween(
            VisibilidadeEvento.PUBLICO, inicio, fim))
        .thenReturn(List.of(publico));

    List<EventoResponse> response = eventoService.listarPorPeriodo(usuarioId, inicio, fim);

    assertEquals(2, response.size());

    verify(eventoRepository).findByUsuarioIdAndAtivoTrueAndDataBetween(usuarioId, inicio, fim);
    verify(eventoRepository)
        .findByVisibilidadeAndAtivoTrueAndDataBetween(VisibilidadeEvento.PUBLICO, inicio, fim);
  }

  @Test
  void naoDeveDuplicarEventoPublicoDoProprioUsuarioNaListagemPorPeriodo() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 31);

    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findByUsuarioIdAndAtivoTrueAndDataBetween(usuarioId, inicio, fim))
        .thenReturn(List.of(evento));
    when(eventoRepository.findByVisibilidadeAndAtivoTrueAndDataBetween(
            VisibilidadeEvento.PUBLICO, inicio, fim))
        .thenReturn(List.of(evento));

    List<EventoResponse> response = eventoService.listarPorPeriodo(usuarioId, inicio, fim);

    assertEquals(1, response.size());
  }

  @Test
  void naoDeveListarEventosQuandoPeriodoForInvalido() {
    LocalDate inicio = LocalDate.of(2026, 12, 31);
    LocalDate fim = LocalDate.of(2026, 12, 1);

    assertThrows(
        IllegalArgumentException.class,
        () -> eventoService.listarPorPeriodo(usuarioId, inicio, fim));

    verifyNoInteractions(eventoRepository);
  }

  @Test
  void deveListarEventosPorCategoria() {
    Evento proprio = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);
    Evento publico = criarEvento(2, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findByUsuarioIdAndAtivoTrueAndCategoria(
            usuarioId, CategoriaEvento.ATIVIDADE_FISICA))
        .thenReturn(List.of(proprio));
    when(eventoRepository.findByVisibilidadeAndAtivoTrue(VisibilidadeEvento.PUBLICO))
        .thenReturn(List.of(publico));

    List<EventoResponse> response =
        eventoService.listarPorCategoria(usuarioId, CategoriaEvento.ATIVIDADE_FISICA);

    assertEquals(2, response.size());
    assertTrue(
        response.stream()
            .allMatch(evento -> evento.getCategoria() == CategoriaEvento.ATIVIDADE_FISICA));
  }

  @Test
  void deveListarEventosPorPeriodoECategoria() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 31);

    Evento proprio = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);
    Evento publico = criarEvento(2, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findByUsuarioIdAndAtivoTrueAndCategoriaAndDataBetween(
            usuarioId, CategoriaEvento.ATIVIDADE_FISICA, inicio, fim))
        .thenReturn(List.of(proprio));
    when(eventoRepository.findByVisibilidadeAndAtivoTrueAndDataBetween(
            VisibilidadeEvento.PUBLICO, inicio, fim))
        .thenReturn(List.of(publico));

    List<EventoResponse> response =
        eventoService.listarPorPeriodoECategoria(
            usuarioId, inicio, fim, CategoriaEvento.ATIVIDADE_FISICA);

    assertEquals(2, response.size());
    assertTrue(
        response.stream()
            .allMatch(evento -> evento.getCategoria() == CategoriaEvento.ATIVIDADE_FISICA));
  }

  @Test
  void deveAtualizarEventoDoProprietario() {
    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);

    AtualizarEventoRequest request = new AtualizarEventoRequest();
    request.setTitulo("Consulta médica");
    request.setDescricao("Consulta de rotina.");
    request.setCategoria(CategoriaEvento.CONSULTA_MEDICA);
    request.setData(LocalDate.of(2026, 12, 22));
    request.setHorario(LocalTime.of(10, 0));
    request.setLocalEvento("Clínica Central");
    request.setVisibilidade(VisibilidadeEvento.PRIVADO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));
    when(eventoRepository.save(any(Evento.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EventoResponse response = eventoService.atualizar(1, usuarioId, request);

    assertEquals("Consulta médica", response.getTitulo());
    assertEquals(CategoriaEvento.CONSULTA_MEDICA, response.getCategoria());
    assertEquals(LocalDate.of(2026, 12, 22), response.getData());
    assertEquals("Clínica Central", response.getLocalEvento());

    verify(eventoRepository).save(evento);
  }

  @Test
  void naoDeveAtualizarEventoDeOutroUsuario() {
    Evento evento = criarEvento(1, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    AtualizarEventoRequest request = new AtualizarEventoRequest();

    assertThrows(
        RecursoNaoEncontradoException.class, () -> eventoService.atualizar(1, usuarioId, request));

    verify(eventoRepository, never()).save(any(Evento.class));
  }

  @Test
  void deveAtualizarEventoParcialmente() {
    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);

    AtualizarEventoParcialRequest request = new AtualizarEventoParcialRequest();
    request.setTitulo("Caminhada de manhã");

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));
    when(eventoRepository.save(any(Evento.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EventoResponse response = eventoService.atualizarParcialmente(1, usuarioId, request);

    assertEquals("Caminhada de manhã", response.getTitulo());
    assertEquals("Atividade física ao ar livre.", response.getDescricao());
    assertEquals(CategoriaEvento.ATIVIDADE_FISICA, response.getCategoria());
    assertEquals(VisibilidadeEvento.PRIVADO, response.getVisibilidade());

    verify(eventoRepository).save(evento);
  }

  @Test
  void deveExcluirEventoLogicamente() {
    Evento evento = criarEvento(1, criarUsuario(usuarioId), VisibilidadeEvento.PRIVADO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));
    when(eventoRepository.save(any(Evento.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    eventoService.excluir(1, usuarioId);

    assertFalse(evento.getAtivo());

    verify(eventoRepository).save(evento);
  }

  @Test
  void naoDeveExcluirEventoDeOutroUsuario() {
    Evento evento = criarEvento(1, criarUsuario(outroUsuarioId), VisibilidadeEvento.PUBLICO);

    when(eventoRepository.findById(1)).thenReturn(Optional.of(evento));

    assertThrows(RecursoNaoEncontradoException.class, () -> eventoService.excluir(1, usuarioId));

    verify(eventoRepository, never()).save(any(Evento.class));
  }
}
