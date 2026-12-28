package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.dto.sentimento.PainelSentimentosResponse;
import br.com.dario.dto.sentimento.RegistrarSentimentoRequest;
import br.com.dario.dto.sentimento.SentimentoResponse;
import br.com.dario.enums.Sentimento;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioSentimento;
import br.com.dario.repository.UsuarioRepository;
import br.com.dario.repository.UsuarioSentimentoRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioSentimentoServiceTest {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private UsuarioSentimentoRepository usuarioSentimentoRepository;

  @InjectMocks private UsuarioSentimentoService usuarioSentimentoService;

  @Test
  void deveAtualizarSentimentoDoMesmoDia() {
    UUID usuarioId = UUID.randomUUID();
    Usuario usuario = new Usuario("Débora", "debora@teste.com", "senha", LocalDate.of(1995, 1, 1));
    usuario.setId(usuarioId);
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);

    UsuarioSentimento registro = new UsuarioSentimento(usuario, Sentimento.TRISTE, hoje);
    registro.setId(10);
    registro.setAtualizadoEm(OffsetDateTime.now());

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(usuarioSentimentoRepository.findByUsuarioIdAndDataRegistro(usuarioId, hoje))
        .thenReturn(Optional.of(registro));
    when(usuarioSentimentoRepository.save(registro)).thenReturn(registro);

    SentimentoResponse response =
        usuarioSentimentoService.cadastrarOuAtualizar(
            usuarioId, new RegistrarSentimentoRequest(Sentimento.FELIZ));

    assertEquals(Sentimento.FELIZ, response.sentimento());
    assertEquals(hoje, response.dataRegistro());
    verify(usuarioSentimentoRepository).save(registro);
  }

  @Test
  void deveCalcularMaisEMenosRegistradosNoMes() {
    UUID usuarioId = UUID.randomUUID();
    Usuario usuario = new Usuario("Débora", "debora@teste.com", "senha", LocalDate.of(1995, 1, 1));
    usuario.setId(usuarioId);
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);
    LocalDate inicio = hoje.withDayOfMonth(1);

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(usuarioSentimentoRepository.findByUsuarioIdAndDataRegistroBetweenOrderByDataRegistroAsc(
            usuarioId, inicio, hoje.withDayOfMonth(hoje.lengthOfMonth())))
        .thenReturn(
            List.of(
                sentimento(usuario, Sentimento.FELIZ, inicio),
                sentimento(usuario, Sentimento.FELIZ, inicio.plusDays(1)),
                sentimento(usuario, Sentimento.TRISTE, inicio.plusDays(2))));

    PainelSentimentosResponse painel = usuarioSentimentoService.buscarPainelMensal(usuarioId);

    assertEquals(Sentimento.FELIZ, painel.maisRegistrado().sentimento());
    assertEquals(2L, painel.maisRegistrado().quantidade());
    assertEquals(Sentimento.TRISTE, painel.menosRegistrado().sentimento());
    assertEquals(1L, painel.menosRegistrado().quantidade());
  }

  private UsuarioSentimento sentimento(Usuario usuario, Sentimento sentimento, LocalDate data) {
    UsuarioSentimento registro = new UsuarioSentimento(usuario, sentimento, data);
    registro.setId(1);
    registro.setAtualizadoEm(OffsetDateTime.now());
    return registro;
  }
}
