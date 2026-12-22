package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.dario.dto.home.PainelResponse;
import br.com.dario.dto.home.ResumoHomeResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.CategoriaPainel;
import br.com.dario.enums.StatusMissao;
import br.com.dario.model.AtividadeFisica;
import br.com.dario.model.Missao;
import br.com.dario.model.UsuarioMeditacao;
import br.com.dario.model.UsuarioMissao;
import br.com.dario.repository.AtividadeFisicaRepository;
import br.com.dario.repository.UsuarioMeditacaoRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PainelServiceTest {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  @Mock private ResumoHomeService resumoHomeService;

  @Mock private UsuarioMissaoRepository usuarioMissaoRepository;

  @Mock private AtividadeFisicaRepository atividadeFisicaRepository;

  @Mock private UsuarioMeditacaoRepository usuarioMeditacaoRepository;

  @InjectMocks private PainelService painelService;

  @Test
  void deveAgruparAtividadesPorMesECategoria() {
    UUID usuarioId = UUID.randomUUID();
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);
    ResumoHomeResponse indicadores = new ResumoHomeResponse(500L, 4L, 12L, 3);
    List<UsuarioMissao> missoes =
        List.of(
            atribuicao(CategoriaMissao.AUTOCUIDADO, StatusMissao.CONCLUIDA, hoje),
            atribuicao(CategoriaMissao.EXERCICIO, StatusMissao.CONCLUIDA, hoje),
            atribuicao(CategoriaMissao.HIDRATACAO, StatusMissao.CONCLUIDA, hoje),
            atribuicao(CategoriaMissao.ALIMENTACAO, StatusMissao.CONCLUIDA, hoje),
            atribuicaoParcial());

    when(resumoHomeService.buscarResumo(usuarioId)).thenReturn(indicadores);
    when(usuarioMissaoRepository.findByUsuarioId(usuarioId)).thenReturn(missoes);

    AtividadeFisica atividadeFisica = mock(AtividadeFisica.class);
    when(atividadeFisica.getDataRegistro()).thenReturn(OffsetDateTime.now(FUSO_HORARIO));
    when(atividadeFisicaRepository.findByUsuarioIdOrderByDataRegistroDesc(usuarioId))
        .thenReturn(List.of(atividadeFisica));

    UsuarioMeditacao meditacao = mock(UsuarioMeditacao.class);
    when(meditacao.getDataRealizacao()).thenReturn(hoje);
    when(usuarioMeditacaoRepository.findByUsuarioId(usuarioId)).thenReturn(List.of(meditacao));

    PainelResponse painel = painelService.buscarPainel(usuarioId);

    assertEquals(indicadores, painel.indicadores());
    assertEquals(6, painel.evolucaoAtividades().size());
    assertEquals(
        6L,
        painel.evolucaoAtividades().stream()
            .filter(item -> item.mes().equals(YearMonth.from(hoje).toString()))
            .findFirst()
            .orElseThrow()
            .quantidade());

    Map<CategoriaPainel, Long> quantidadesPorCategoria =
        painel.distribuicaoAtividades().stream()
            .collect(
                Collectors.toMap(item -> item.categoria(), item -> item.quantidade(), (a, b) -> a));

    assertEquals(1L, quantidadesPorCategoria.get(CategoriaPainel.AUTOCUIDADO));
    assertEquals(2L, quantidadesPorCategoria.get(CategoriaPainel.EXERCICIOS));
    assertEquals(1L, quantidadesPorCategoria.get(CategoriaPainel.HIDRATACAO));
    assertEquals(1L, quantidadesPorCategoria.get(CategoriaPainel.MEDITACAO));
    assertEquals(1L, quantidadesPorCategoria.get(CategoriaPainel.ALIMENTACAO));
  }

  private UsuarioMissao atribuicao(
      CategoriaMissao categoria, StatusMissao status, LocalDate dataAtribuicao) {
    Missao missao = mock(Missao.class);
    when(missao.getCategoria()).thenReturn(categoria);

    UsuarioMissao atribuicao = mock(UsuarioMissao.class);
    when(atribuicao.getMissao()).thenReturn(missao);
    when(atribuicao.getStatus()).thenReturn(status);
    when(atribuicao.getDataAtribuicao()).thenReturn(dataAtribuicao);

    return atribuicao;
  }

  private UsuarioMissao atribuicaoParcial() {
    UsuarioMissao atribuicao = mock(UsuarioMissao.class);
    when(atribuicao.getStatus()).thenReturn(StatusMissao.PARCIALMENTE_REALIZADA);

    return atribuicao;
  }
}
