package br.com.dario.dto.sentimento;

import br.com.dario.enums.Sentimento;
import jakarta.validation.constraints.NotNull;

public record RegistrarSentimentoRequest(
    @NotNull(message = "O sentimento é obrigatório.") Sentimento sentimento) {}
