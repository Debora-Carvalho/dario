package br.com.dario.dto.atividadefisica;

import java.time.OffsetDateTime;

public record AtividadeFisicaResponse(
    Integer id,
    Integer exercicioId,
    String nomeExercicio,
    String categoria,
    Integer duracaoMinutos,
    OffsetDateTime dataRegistro,
    Integer xp) {}
