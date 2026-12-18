package br.com.dario.dto.meditacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtualizarMeditacaoRequest {

  @NotBlank(message = "O título é obrigatório.")
  @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
  private String titulo;

  @NotBlank(message = "A descrição é obrigatória.")
  private String descricao;

  @NotNull(message = "A duração é obrigatória.")
  @Positive(message = "A duração deve ser maior que zero.")
  private Integer duracaoMinutos;

  @NotBlank(message = "A instrução é obrigatória.")
  private String instrucao;

  @NotNull(message = "O status de atividade é obrigatório.")
  private Boolean ativa;
}
