package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.repository.UsuarioDiaAtividadeRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioDiaAtividadeServiceTest {

  @Mock private UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @InjectMocks private UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  @Test
  void deveRegistrarDiaAtivoParaUsuarioExistente() {
    UUID usuarioId = UUID.randomUUID();
    LocalDate data = LocalDate.of(2026, 12, 21);

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);

    usuarioDiaAtividadeService.registrarDiaAtivo(usuarioId, data);

    verify(usuarioDiaAtividadeRepository).registrarDiaAtivo(usuarioId, data);
  }

  @Test
  void naoDeveRegistrarDiaAtivoParaUsuarioInexistente() {
    UUID usuarioId = UUID.randomUUID();
    LocalDate data = LocalDate.of(2026, 12, 21);

    when(usuarioRepository.existsById(usuarioId)).thenReturn(false);

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> usuarioDiaAtividadeService.registrarDiaAtivo(usuarioId, data));

    verify(usuarioDiaAtividadeRepository, never()).registrarDiaAtivo(usuarioId, data);
  }
}
