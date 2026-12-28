package br.com.dario.dto.sentimento;

import br.com.dario.enums.Sentimento;
import br.com.dario.enums.TipoSentimento;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record SentimentoResponse(
    Integer id,
    Sentimento sentimento,
    String label,
    TipoSentimento tipo,
    LocalDate dataRegistro,
    OffsetDateTime atualizadoEm) {}
