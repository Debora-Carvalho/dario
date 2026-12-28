package br.com.dario.service;

import br.com.dario.dto.home.DistribuicaoAtividadesResponse;
import br.com.dario.dto.home.EvolucaoAtividadesResponse;
import br.com.dario.dto.home.PainelResponse;
import br.com.dario.dto.home.ResumoHomeResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.CategoriaPainel;
import br.com.dario.enums.StatusMissao;
import br.com.dario.model.AtividadeFisica;
import br.com.dario.model.UsuarioMeditacao;
import br.com.dario.model.UsuarioMissao;
import br.com.dario.repository.AtividadeFisicaRepository;
import br.com.dario.repository.UsuarioMeditacaoRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PainelService {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");
  private static final int MESES_EXIBIDOS = 6;

  private final ResumoHomeService resumoHomeService;
  private final UsuarioMissaoRepository usuarioMissaoRepository;
  private final AtividadeFisicaRepository atividadeFisicaRepository;
  private final UsuarioMeditacaoRepository usuarioMeditacaoRepository;

  public PainelService(
      ResumoHomeService resumoHomeService,
      UsuarioMissaoRepository usuarioMissaoRepository,
      AtividadeFisicaRepository atividadeFisicaRepository,
      UsuarioMeditacaoRepository usuarioMeditacaoRepository) {
    this.resumoHomeService = resumoHomeService;
    this.usuarioMissaoRepository = usuarioMissaoRepository;
    this.atividadeFisicaRepository = atividadeFisicaRepository;
    this.usuarioMeditacaoRepository = usuarioMeditacaoRepository;
  }

  @Cacheable(cacheNames = "painel-resultados", key = "#usuarioId")
  public PainelResponse buscarPainel(UUID usuarioId) {
    ResumoHomeResponse indicadores = resumoHomeService.buscarResumo(usuarioId);
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);
    YearMonth primeiroMes = YearMonth.from(hoje).minusMonths(MESES_EXIBIDOS - 1);
    LocalDate inicioPeriodo = primeiroMes.atDay(1);

    Map<YearMonth, Long> evolucao = criarEvolucaoVazia(primeiroMes);
    Map<CategoriaPainel, Long> distribuicao = criarDistribuicaoVazia();

    for (UsuarioMissao atribuicao : usuarioMissaoRepository.findByUsuarioId(usuarioId)) {
      if (atribuicao.getStatus() != StatusMissao.CONCLUIDA) {
        continue;
      }

      LocalDate data = atribuicao.getDataAtribuicao();
      registrarEvolucao(evolucao, data, inicioPeriodo, hoje);
      registrarMissao(distribuicao, atribuicao.getMissao().getCategoria());
    }

    for (AtividadeFisica atividade :
        atividadeFisicaRepository.findByUsuarioIdOrderByDataRegistroDesc(usuarioId)) {
      LocalDate data = atividade.getDataRegistro().atZoneSameInstant(FUSO_HORARIO).toLocalDate();
      registrarEvolucao(evolucao, data, inicioPeriodo, hoje);
      incrementar(distribuicao, CategoriaPainel.EXERCICIOS);
    }

    for (UsuarioMeditacao meditacao : usuarioMeditacaoRepository.findByUsuarioId(usuarioId)) {
      LocalDate data = meditacao.getDataRealizacao();
      registrarEvolucao(evolucao, data, inicioPeriodo, hoje);
      incrementar(distribuicao, CategoriaPainel.MEDITACAO);
    }

    return new PainelResponse(
        indicadores, converterEvolucao(evolucao), converterDistribuicao(distribuicao));
  }

  private Map<YearMonth, Long> criarEvolucaoVazia(YearMonth primeiroMes) {
    Map<YearMonth, Long> evolucao = new LinkedHashMap<>();

    for (int mes = 0; mes < MESES_EXIBIDOS; mes++) {
      evolucao.put(primeiroMes.plusMonths(mes), 0L);
    }

    return evolucao;
  }

  private Map<CategoriaPainel, Long> criarDistribuicaoVazia() {
    Map<CategoriaPainel, Long> distribuicao = new EnumMap<>(CategoriaPainel.class);

    for (CategoriaPainel categoria : CategoriaPainel.values()) {
      distribuicao.put(categoria, 0L);
    }

    return distribuicao;
  }

  private void registrarMissao(Map<CategoriaPainel, Long> distribuicao, CategoriaMissao categoria) {
    CategoriaPainel categoriaPainel =
        switch (categoria) {
          case AUTOCUIDADO -> CategoriaPainel.AUTOCUIDADO;
          case EXERCICIO -> CategoriaPainel.EXERCICIOS;
          case HIDRATACAO -> CategoriaPainel.HIDRATACAO;
          case ALIMENTACAO -> CategoriaPainel.ALIMENTACAO;
        };

    incrementar(distribuicao, categoriaPainel);
  }

  private void registrarEvolucao(
      Map<YearMonth, Long> evolucao, LocalDate data, LocalDate inicioPeriodo, LocalDate hoje) {
    if (data.isBefore(inicioPeriodo) || data.isAfter(hoje)) {
      return;
    }

    YearMonth mes = YearMonth.from(data);
    evolucao.computeIfPresent(mes, (chave, quantidade) -> quantidade + 1);
  }

  private void incrementar(Map<CategoriaPainel, Long> distribuicao, CategoriaPainel categoria) {
    distribuicao.compute(categoria, (chave, quantidade) -> quantidade + 1);
  }

  private List<EvolucaoAtividadesResponse> converterEvolucao(Map<YearMonth, Long> evolucao) {
    List<EvolucaoAtividadesResponse> resultado = new ArrayList<>();

    evolucao.forEach(
        (mes, quantidade) ->
            resultado.add(new EvolucaoAtividadesResponse(mes.toString(), quantidade)));

    return resultado;
  }

  private List<DistribuicaoAtividadesResponse> converterDistribuicao(
      Map<CategoriaPainel, Long> distribuicao) {
    List<DistribuicaoAtividadesResponse> resultado = new ArrayList<>();

    distribuicao.forEach(
        (categoria, quantidade) ->
            resultado.add(new DistribuicaoAtividadesResponse(categoria, quantidade)));

    return resultado;
  }
}
