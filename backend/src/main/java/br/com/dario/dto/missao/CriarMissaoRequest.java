package br.com.dario.dto.missao;

import br.com.dario.enums.CategoriaMissao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CriarMissaoRequest(
    @NotBlank @Size(max = 120) String titulo,
    @NotBlank String descricao,
    @NotNull CategoriaMissao categoria,
    @NotNull @Positive Integer xp,
    Boolean disponivel) {

  public CriarMissaoRequest {
    if (disponivel == null) {
      disponivel = true;
    }
  }
}
