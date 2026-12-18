package br.com.dario.dto.evento;

import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AtualizarEventoParcialRequest {

  @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
  private String titulo;

  private String descricao;

  private CategoriaEvento categoria;

  private LocalDate data;

  private LocalTime horario;

  @Size(max = 200, message = "O local deve ter no máximo 200 caracteres.")
  private String localEvento;

  private VisibilidadeEvento visibilidade;
}
