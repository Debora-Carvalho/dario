package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.dto.atividadefisica.RegistrarAtividadeFisicaRequest;
import br.com.dario.enums.OrigemXp;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.AtividadeFisica;
import br.com.dario.model.Exercicio;
import br.com.dario.model.Usuario;
import br.com.dario.repository.AtividadeFisicaRepository;
import br.com.dario.repository.ExercicioRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AtividadeFisicaServiceTest {

  @Mock private AtividadeFisicaRepository atividadeFisicaRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private ExercicioRepository exercicioRepository;

  @Mock private MovimentacaoXpService movimentacaoXpService;

  @Mock private UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  @InjectMocks private AtividadeFisicaService atividadeFisicaService;

  private UUID usuarioId;
  private Usuario usuario;
  private Exercicio exercicio;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = new Usuario("Usuário Teste", "teste@email.com", "senha", LocalDate.of(2000, 1, 1));

    usuario.setId(usuarioId);

    exercicio =
        new Exercicio(
            null,
            "Caminhada",
            "Caminhada leve",
            "Cardio",
            20,
            "INICIANTE",
            null,
            "Pernas",
            null,
            "PUBLICO");

    exercicio.setId(10);
  }

  @Test
  void deveRegistrarAtividadeConcederXpERegistrarDiaAtivo() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(exercicioRepository.findByIdAndAtivoTrue(10)).thenReturn(Optional.of(exercicio));

    when(atividadeFisicaRepository.save(any(AtividadeFisica.class)))
        .thenAnswer(
            invocation -> {
              AtividadeFisica atividade = invocation.getArgument(0);
              atividade.setId(1);
              return atividade;
            });

    var response =
        atividadeFisicaService.registrar(usuarioId, new RegistrarAtividadeFisicaRequest(10));

    assertEquals(1, response.id());
    assertEquals(10, response.exercicioId());
    assertEquals("Caminhada", response.nomeExercicio());
    assertEquals(20, response.duracaoMinutos());
    assertEquals(25, response.xp());

    verify(movimentacaoXpService).registrar(usuario, OrigemXp.EXERCICIO, 1, 25);

    verify(usuarioDiaAtividadeService).registrarDiaAtivo(usuarioId);
  }

  @Test
  void naoDeveRegistrarExercicioPrivadoDeOutroUsuario() {
    UUID outroUsuarioId = UUID.randomUUID();

    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@email.com", "senha", LocalDate.of(2000, 1, 1));

    outroUsuario.setId(outroUsuarioId);

    exercicio.setUsuario(outroUsuario);
    exercicio.setVisibilidade("PRIVADO");

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(exercicioRepository.findByIdAndAtivoTrue(10)).thenReturn(Optional.of(exercicio));

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> atividadeFisicaService.registrar(usuarioId, new RegistrarAtividadeFisicaRequest(10)));

    verify(atividadeFisicaRepository, never()).save(any(AtividadeFisica.class));

    verify(movimentacaoXpService, never()).registrar(any(), any(), anyInt(), anyInt());
  }

  @Test
  void naoDeveRegistrarExercicioInexistenteOuInativo() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(exercicioRepository.findByIdAndAtivoTrue(10)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> atividadeFisicaService.registrar(usuarioId, new RegistrarAtividadeFisicaRequest(10)));

    verify(atividadeFisicaRepository, never()).save(any(AtividadeFisica.class));
  }

  @Test
  void naoDeveRegistrarAtividadeParaUsuarioInexistente() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> atividadeFisicaService.registrar(usuarioId, new RegistrarAtividadeFisicaRequest(10)));

    verify(exercicioRepository, never()).findByIdAndAtivoTrue(anyInt());
  }
}
