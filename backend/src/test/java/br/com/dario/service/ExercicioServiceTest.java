package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.dario.dto.exercicio.AtualizarExercicioParcialRequest;
import br.com.dario.dto.exercicio.AtualizarExercicioRequest;
import br.com.dario.dto.exercicio.CriarExercicioRequest;
import br.com.dario.dto.exercicio.ExercicioResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Exercicio;
import br.com.dario.model.Usuario;
import br.com.dario.repository.ExercicioRepository;
import br.com.dario.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExercicioServiceTest {

  @Mock private ExercicioRepository exercicioRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @InjectMocks private ExercicioService exercicioService;

  private UUID usuarioId;
  private Usuario usuario;
  private Exercicio exercicio;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = mock(Usuario.class);

    exercicio =
        new Exercicio(
            usuario,
            "Caminhada",
            "Caminhada leve ao ar livre.",
            "CARDIO",
            30,
            "INICIANTE",
            null,
            "PERNAS",
            null,
            "PUBLICO");

    exercicio.setId(1);
  }

  @Test
  void deveCriarExercicio() {
    when(usuario.getId()).thenReturn(usuarioId);

    CriarExercicioRequest request =
        new CriarExercicioRequest(
            "Caminhada",
            "Caminhada leve ao ar livre.",
            "CARDIO",
            30,
            "INICIANTE",
            null,
            "PERNAS",
            null,
            "PUBLICO");

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(exercicioRepository.save(any(Exercicio.class)))
        .thenAnswer(
            invocation -> {
              Exercicio salvo = invocation.getArgument(0);
              salvo.setId(1);
              return salvo;
            });

    ExercicioResponse response = exercicioService.criar(usuarioId, request);

    assertNotNull(response);
    assertEquals(1, response.id());
    assertEquals("Caminhada", response.nome());
    assertEquals(usuarioId, response.usuarioId());
    assertFalse(response.oficial());

    verify(usuarioRepository).findById(usuarioId);
    verify(exercicioRepository).save(any(Exercicio.class));
  }

  @Test
  void deveLancarExcecaoAoCriarExercicioComUsuarioInexistente() {
    CriarExercicioRequest request =
        new CriarExercicioRequest(
            "Caminhada",
            "Caminhada leve.",
            "CARDIO",
            30,
            "INICIANTE",
            null,
            "PERNAS",
            null,
            "PUBLICO");

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> exercicioService.criar(usuarioId, request));

    verify(exercicioRepository, never()).save(any());
  }

  @Test
  void deveListarExerciciosPublicosEProprios() {
    Exercicio exercicioPublico =
        new Exercicio(
            null,
            "Alongamento",
            "Alongamento geral.",
            "FLEXIBILIDADE",
            15,
            "INICIANTE",
            null,
            "CORPO_INTEIRO",
            null,
            "PUBLICO");

    exercicioPublico.setId(2);

    when(exercicioRepository.findByVisibilidadeAndAtivoTrue("PUBLICO"))
        .thenReturn(List.of(exercicioPublico));

    when(exercicioRepository.findByUsuarioIdAndAtivoTrue(usuarioId)).thenReturn(List.of(exercicio));

    List<ExercicioResponse> response = exercicioService.listarDisponiveis(usuarioId);

    assertEquals(2, response.size());
    assertTrue(response.stream().anyMatch(ExercicioResponse::oficial));
    assertTrue(response.stream().anyMatch(item -> !item.oficial()));

    verify(exercicioRepository).findByVisibilidadeAndAtivoTrue("PUBLICO");
    verify(exercicioRepository).findByUsuarioIdAndAtivoTrue(usuarioId);
  }

  @Test
  void deveBuscarExercicioPublico() {
    when(usuario.getId()).thenReturn(usuarioId);

    exercicio.setVisibilidade("PUBLICO");

    when(exercicioRepository.findByIdAndAtivoTrue(1)).thenReturn(Optional.of(exercicio));

    ExercicioResponse response = exercicioService.buscarPorId(1, UUID.randomUUID());

    assertEquals(1, response.id());
    assertEquals("Caminhada", response.nome());
  }

  @Test
  void deveBuscarExercicioPrivadoDoProprioUsuario() {
    when(usuario.getId()).thenReturn(usuarioId);

    exercicio.setVisibilidade("PRIVADO");

    when(exercicioRepository.findByIdAndAtivoTrue(1)).thenReturn(Optional.of(exercicio));

    ExercicioResponse response = exercicioService.buscarPorId(1, usuarioId);

    assertEquals(1, response.id());
    assertEquals("PRIVADO", response.visibilidade());
  }

  @Test
  void naoDevePermitirConsultarExercicioPrivadoDeOutroUsuario() {
    when(usuario.getId()).thenReturn(usuarioId);

    exercicio.setVisibilidade("PRIVADO");

    when(exercicioRepository.findByIdAndAtivoTrue(1)).thenReturn(Optional.of(exercicio));

    UUID outroUsuarioId = UUID.randomUUID();

    assertThrows(
        RecursoNaoEncontradoException.class, () -> exercicioService.buscarPorId(1, outroUsuarioId));
  }

  @Test
  void deveLancarExcecaoAoBuscarExercicioInexistente() {
    when(exercicioRepository.findByIdAndAtivoTrue(99)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> exercicioService.buscarPorId(99, usuarioId));
  }

  @Test
  void deveAtualizarExercicio() {
    AtualizarExercicioRequest request =
        new AtualizarExercicioRequest(
            "Corrida",
            "Corrida leve.",
            "CARDIO",
            40,
            "INTERMEDIARIO",
            null,
            "PERNAS",
            null,
            "PUBLICO");

    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.of(exercicio));

    when(exercicioRepository.save(any(Exercicio.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    ExercicioResponse response = exercicioService.atualizar(1, usuarioId, request);

    assertEquals("Corrida", response.nome());
    assertEquals(40, response.duracaoMinutos());
    assertEquals("INTERMEDIARIO", response.dificuldade());

    verify(exercicioRepository).save(exercicio);
  }

  @Test
  void deveAtualizarExercicioParcialmente() {
    AtualizarExercicioParcialRequest request = new AtualizarExercicioParcialRequest();
    request.setNome("Caminhada rápida");
    request.setDuracaoMinutos(45);

    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.of(exercicio));

    when(exercicioRepository.save(any(Exercicio.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    ExercicioResponse response = exercicioService.atualizarParcial(1, usuarioId, request);

    assertEquals("Caminhada rápida", response.nome());
    assertEquals(45, response.duracaoMinutos());
    assertEquals("CARDIO", response.categoria());

    verify(exercicioRepository).save(exercicio);
  }

  @Test
  void devePermitirLimparMateriaisNoPatch() {
    exercicio.setMateriais("Tênis e garrafa de água");

    AtualizarExercicioParcialRequest request = new AtualizarExercicioParcialRequest();
    request.setMateriais(null);

    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.of(exercicio));

    when(exercicioRepository.save(any(Exercicio.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    ExercicioResponse response = exercicioService.atualizarParcial(1, usuarioId, request);

    assertNull(response.materiais());
  }

  @Test
  void naoDevePermitirAtualizarExercicioDeOutroUsuario() {
    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.empty());

    AtualizarExercicioParcialRequest request = new AtualizarExercicioParcialRequest();
    request.setNome("Novo nome");

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> exercicioService.atualizarParcial(1, usuarioId, request));

    verify(exercicioRepository, never()).save(any());
  }

  @Test
  void deveExcluirExercicioLogicamente() {
    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.of(exercicio));

    exercicioService.excluir(1, usuarioId);

    assertFalse(exercicio.getAtivo());

    verify(exercicioRepository).save(exercicio);
  }

  @Test
  void naoDevePermitirExcluirExercicioDeOutroUsuario() {
    when(exercicioRepository.findByIdAndUsuarioIdAndAtivoTrue(1, usuarioId))
        .thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> exercicioService.excluir(1, usuarioId));

    verify(exercicioRepository, never()).save(any());
  }
}
