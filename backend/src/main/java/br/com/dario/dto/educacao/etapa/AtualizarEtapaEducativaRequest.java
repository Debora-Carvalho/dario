package br.com.dario.dto.educacao.etapa;

import br.com.dario.enums.TipoEtapaEducativa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record AtualizarEtapaEducativaRequest(
    @NotNull(message = "O tipo da etapa é obrigatório.") TipoEtapaEducativa tipo,
    @NotBlank(message = "O texto da etapa é obrigatório.") String texto,
    @NotNull(message = "A ordem da etapa é obrigatória.")
        @Positive(message = "A ordem deve ser maior que zero.")
        Integer ordem,
    @PositiveOrZero(message = "O ID da próxima etapa deve ser positivo.") Integer proximaEtapaId) {}
