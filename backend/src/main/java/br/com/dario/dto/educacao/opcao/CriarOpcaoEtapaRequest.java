package br.com.dario.dto.educacao.opcao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CriarOpcaoEtapaRequest(
    @NotNull(message = "A etapa é obrigatória.")
        @Positive(message = "O ID da etapa deve ser positivo.")
        Integer etapaId,
    @NotBlank(message = "O texto da opção é obrigatório.")
        @Size(max = 255, message = "O texto deve ter no máximo 255 caracteres.")
        String texto,
    @NotNull(message = "Informe se a opção está correta.") Boolean correta,
    String explicacao,
    @Positive(message = "O ID da próxima etapa deve ser positivo.") Integer proximaEtapaId) {}
