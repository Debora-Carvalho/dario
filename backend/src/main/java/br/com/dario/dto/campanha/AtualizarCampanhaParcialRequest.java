package br.com.dario.dto.campanha;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtualizarCampanhaParcialRequest {

  @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
  private String titulo;

  private String descricao;

  @Size(max = 60, message = "A categoria deve ter no máximo 60 caracteres.")
  private String categoria;

  private Boolean recorrente;

  private Integer mesInicio;

  private Integer diaInicio;

  private Integer mesFim;

  private Integer diaFim;

  private java.time.LocalDate dataInicio;

  private java.time.LocalDate dataFim;

  @Pattern(
      regexp = "^#[0-9A-Fa-f]{6}$",
      message = "A cor deve estar no formato hexadecimal, por exemplo #A78BC2.")
  private String corFaixa;
}
