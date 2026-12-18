package br.com.dario.dto.evento;

import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtualizarEventoRequest {

  @NotBlank(message = "O título é obrigatório.")
  @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
  private String titulo;

  @NotBlank(message = "A descrição é obrigatória.")
  private String descricao;

  @NotNull(message = "A categoria é obrigatória.")
  private CategoriaEvento categoria;

  @NotNull(message = "A data é obrigatória.")
  private LocalDate data;

  @NotNull(message = "O horário é obrigatório.")
  private LocalTime horario;

  @NotBlank(message = "O local é obrigatório.")
  @Size(max = 200, message = "O local deve ter no máximo 200 caracteres.")
  private String localEvento;

  @NotNull(message = "A visibilidade é obrigatória.")
  private VisibilidadeEvento visibilidade;
}
