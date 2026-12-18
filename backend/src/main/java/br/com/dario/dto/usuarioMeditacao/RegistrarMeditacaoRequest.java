package br.com.dario.dto.usuarioMeditacao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrarMeditacaoRequest {

  @NotNull(message = "O ID da meditação é obrigatório.")
  @Positive(message = "O ID da meditação deve ser maior que zero.")
  private Integer meditacaoId;
}
