package br.com.dario.dto.educacao.sessao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record IniciarSessaoEducativaRequest(
    @NotNull(message = "O conteúdo educativo é obrigatório.")
        @Positive(message = "O ID do conteúdo deve ser positivo.")
        Integer conteudoId) {}
