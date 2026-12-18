package br.com.dario.dto.campanha;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtualizarCampanhaRequest {

  @NotBlank(message = "O título é obrigatório.")
  @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
  private String titulo;

  @NotBlank(message = "A descrição é obrigatória.")
  private String descricao;

  @NotBlank(message = "A categoria é obrigatória.")
  @Size(max = 60, message = "A categoria deve ter no máximo 60 caracteres.")
  private String categoria;

  @NotNull(message = "Informe se a campanha é recorrente.")
  private Boolean recorrente;

  private Integer mesInicio;

  private Integer diaInicio;

  private Integer mesFim;

  private Integer diaFim;

  private java.time.LocalDate dataInicio;

  private java.time.LocalDate dataFim;

  @NotBlank(message = "A cor da faixa é obrigatória.")
  @Pattern(
      regexp = "^#[0-9A-Fa-f]{6}$",
      message = "A cor deve estar no formato hexadecimal, por exemplo #A78BC2.")
  private String corFaixa;
}
