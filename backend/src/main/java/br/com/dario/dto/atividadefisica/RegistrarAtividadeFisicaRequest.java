package br.com.dario.dto.atividadefisica;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RegistrarAtividadeFisicaRequest(@NotNull @Positive Integer exercicioId) {}
