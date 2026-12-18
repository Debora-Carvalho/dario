package br.com.dario.dto.evento;

import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EventoResponse {

  private Integer id;
  private UUID usuarioId;
  private String titulo;
  private String descricao;
  private CategoriaEvento categoria;
  private LocalDate data;
  private LocalTime horario;
  private String localEvento;
  private VisibilidadeEvento visibilidade;
  private Boolean ativo;
}
