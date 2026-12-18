package br.com.dario.dto.missao;

import br.com.dario.enums.StatusMissao;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusMissaoRequest(@NotNull StatusMissao status) {}
