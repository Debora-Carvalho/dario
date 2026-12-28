package br.com.dario.dto.sentimento;

import java.time.YearMonth;
import java.util.List;

public record PainelSentimentosResponse(
    YearMonth mes,
    SentimentoResumoResponse maisRegistrado,
    SentimentoResumoResponse menosRegistrado,
    List<SentimentoResponse> registros) {}
