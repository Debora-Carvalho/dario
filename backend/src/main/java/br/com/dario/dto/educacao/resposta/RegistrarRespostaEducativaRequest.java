package br.com.dario.dto.educacao.resposta;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RegistrarRespostaEducativaRequest(
    @NotNull(message = "A etapa educativa é obrigatória.")
        @Positive(message = "O ID da etapa deve ser positivo.")
        Integer etapaId,
    @NotNull(message = "A opção escolhida é obrigatória.")
        @Positive(message = "O ID da opção deve ser positivo.")
        Integer opcaoId) {}
