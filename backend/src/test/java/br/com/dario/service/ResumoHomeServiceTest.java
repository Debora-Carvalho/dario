package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import br.com.dario.dto.home.ResumoHomeResponse;
import br.com.dario.dto.movimentacaoXP.ResumoXpResponse;
import br.com.dario.enums.StatusMissao;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.UsuarioDiaAtividade;
import br.com.dario.repository.UsuarioDiaAtividadeRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResumoHomeServiceTest {

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private UsuarioMissaoRepository usuarioMissaoRepository;

  @Mock private UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository;

  @Mock private MovimentacaoXpService movimentacaoXpService;

  @InjectMocks private ResumoHomeService resumoHomeService;

  @Test
  void deveRetornarIndicadoresDoUsuario() {
    UUID usuarioId = UUID.randomUUID();
    LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(movimentacaoXpService.buscarResumo(usuarioId)).thenReturn(new ResumoXpResponse(340L));
    when(usuarioMissaoRepository.countByUsuarioIdAndStatus(usuarioId, StatusMissao.CONCLUIDA))
        .thenReturn(12L);
    when(usuarioDiaAtividadeRepository
            .findByUsuarioIdAndDataAtividadeLessThanEqualOrderByDataAtividadeDesc(usuarioId, hoje))
        .thenReturn(
            List.of(
                dia(hoje), dia(hoje.minusDays(1)), dia(hoje.minusDays(2)), dia(hoje.minusDays(4))));

    ResumoHomeResponse resumo = resumoHomeService.buscarResumo(usuarioId);

    assertEquals(340L, resumo.xpTotal());
    assertEquals(12L, resumo.missoesConcluidas());
    assertEquals(4L, resumo.diasAtivos());
    assertEquals(3, resumo.sequenciaDias());
  }

  @Test
  void deveRetornarErroQuandoUsuarioNaoExiste() {
    UUID usuarioId = UUID.randomUUID();

    when(usuarioRepository.existsById(usuarioId)).thenReturn(false);

    assertThrows(
        RecursoNaoEncontradoException.class, () -> resumoHomeService.buscarResumo(usuarioId));
  }

  @Test
  void deveContarSequenciaIniciadaOntem() {
    LocalDate hoje = LocalDate.of(2026, 12, 21);

    assertEquals(
        3,
        ResumoHomeService.calcularSequenciaAtual(
            List.of(hoje.minusDays(1), hoje.minusDays(2), hoje.minusDays(3)), hoje));
  }

  @Test
  void deveInterromperSequenciaQuandoHaUmDiaSemAtividade() {
    LocalDate hoje = LocalDate.of(2026, 12, 21);

    assertEquals(
        2,
        ResumoHomeService.calcularSequenciaAtual(
            List.of(hoje, hoje.minusDays(1), hoje.minusDays(3)), hoje));
  }

  @Test
  void deveRetornarZeroQuandoUltimoDiaAtivoFoiAntesDeOntem() {
    LocalDate hoje = LocalDate.of(2026, 12, 21);

    assertEquals(0, ResumoHomeService.calcularSequenciaAtual(List.of(hoje.minusDays(2)), hoje));
  }

  @Test
  void deveRetornarZeroSemDiasAtivos() {
    assertEquals(
        0, ResumoHomeService.calcularSequenciaAtual(List.of(), LocalDate.of(2026, 12, 21)));
  }

  private UsuarioDiaAtividade dia(LocalDate data) {
    UsuarioDiaAtividade dia = new UsuarioDiaAtividade();
    dia.setDataAtividade(data);
    return dia;
  }
}
