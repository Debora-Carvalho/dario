package br.com.dario.dto.sentimento;

import br.com.dario.enums.Sentimento;
import br.com.dario.enums.TipoSentimento;

public record SentimentoResumoResponse(
    Sentimento sentimento, String label, TipoSentimento tipo, long quantidade) {}
