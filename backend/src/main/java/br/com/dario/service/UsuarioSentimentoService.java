package br.com.dario.service;

import br.com.dario.dto.sentimento.PainelSentimentosResponse;
import br.com.dario.dto.sentimento.RegistrarSentimentoRequest;
import br.com.dario.dto.sentimento.SentimentoResponse;
import br.com.dario.dto.sentimento.SentimentoResumoResponse;
import br.com.dario.enums.Sentimento;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioSentimento;
import br.com.dario.repository.UsuarioRepository;
import br.com.dario.repository.UsuarioSentimentoRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioSentimentoService {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  private final UsuarioRepository usuarioRepository;
  private final UsuarioSentimentoRepository usuarioSentimentoRepository;

  public UsuarioSentimentoService(
      UsuarioRepository usuarioRepository,
      UsuarioSentimentoRepository usuarioSentimentoRepository) {
    this.usuarioRepository = usuarioRepository;
    this.usuarioSentimentoRepository = usuarioSentimentoRepository;
  }

  @Transactional
  @CacheEvict(
      cacheNames = {"painel-resultados", "sentimentos-usuario", "sentimento-hoje"},
      key = "#usuarioId",
      allEntries = false)
  public SentimentoResponse cadastrarOuAtualizar(
      UUID usuarioId, RegistrarSentimentoRequest request) {
    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    LocalDate hoje = LocalDate.now(FUSO_HORARIO);
    UsuarioSentimento registro =
        usuarioSentimentoRepository
            .findByUsuarioIdAndDataRegistro(usuarioId, hoje)
            .orElseGet(() -> new UsuarioSentimento(usuario, request.sentimento(), hoje));

    registro.setUsuario(usuario);
    registro.setSentimento(request.sentimento());
    registro.setDataRegistro(hoje);

    return toResponse(usuarioSentimentoRepository.save(registro));
  }

  @Transactional(readOnly = true)
  @Cacheable(cacheNames = "sentimento-hoje", key = "#usuarioId")
  public SentimentoResponse buscarHoje(UUID usuarioId) {
    validarUsuario(usuarioId);
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);

    return usuarioSentimentoRepository
        .findByUsuarioIdAndDataRegistro(usuarioId, hoje)
        .map(this::toResponse)
        .orElse(null);
  }

  @Transactional(readOnly = true)
  @Cacheable(cacheNames = "sentimentos-usuario", key = "#usuarioId")
  public PainelSentimentosResponse buscarPainelMensal(UUID usuarioId) {
    validarUsuario(usuarioId);

    YearMonth mesAtual = YearMonth.now(FUSO_HORARIO);
    LocalDate inicio = mesAtual.atDay(1);
    LocalDate fim = mesAtual.atEndOfMonth();

    List<UsuarioSentimento> registros =
        usuarioSentimentoRepository.findByUsuarioIdAndDataRegistroBetweenOrderByDataRegistroAsc(
            usuarioId, inicio, fim);

    Map<Sentimento, Long> totais = new EnumMap<>(Sentimento.class);
    for (UsuarioSentimento registro : registros) {
      totais.merge(registro.getSentimento(), 1L, Long::sum);
    }

    SentimentoResumoResponse maisRegistrado = encontrarResumo(totais, true);
    SentimentoResumoResponse menosRegistrado = encontrarResumo(totais, false);

    List<SentimentoResponse> responses = registros.stream().map(this::toResponse).toList();

    return new PainelSentimentosResponse(mesAtual, maisRegistrado, menosRegistrado, responses);
  }

  private SentimentoResumoResponse encontrarResumo(Map<Sentimento, Long> totais, boolean maior) {
    if (totais.isEmpty()) {
      return null;
    }

    Sentimento selecionado =
        totais.entrySet().stream()
            .reduce(
                (a, b) ->
                    maior
                        ? a.getValue() >= b.getValue() ? a : b
                        : a.getValue() <= b.getValue() ? a : b)
            .orElseThrow()
            .getKey();

    return new SentimentoResumoResponse(
        selecionado, selecionado.getLabel(), selecionado.getTipo(), totais.get(selecionado));
  }

  private void validarUsuario(UUID usuarioId) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }
  }

  private SentimentoResponse toResponse(UsuarioSentimento registro) {
    Sentimento sentimento = registro.getSentimento();
    return new SentimentoResponse(
        registro.getId(),
        sentimento,
        sentimento.getLabel(),
        sentimento.getTipo(),
        registro.getDataRegistro(),
        registro.getAtualizadoEm());
  }
}
