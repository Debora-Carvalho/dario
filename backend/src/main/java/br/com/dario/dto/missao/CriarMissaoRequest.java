package br.com.dario.dto.missao;

import br.com.dario.enums.CategoriaMissao;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarMissaoRequest(
    @NotBlank @Size(max = 120) String titulo,
    @NotBlank String descricao,
    @NotNull CategoriaMissao categoria,
    @NotNull @Min(5) @Max(20) Integer xp,
    Boolean disponivel) {

  public CriarMissaoRequest {
    if (disponivel == null) {
      disponivel = true;
    }
  }
}
