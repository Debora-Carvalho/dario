package br.com.dario.dto.usuarioMeditacao;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsuarioMeditacaoResponse {

  private Integer id;
  private Integer meditacaoId;
  private String titulo;
  private Integer duracaoMinutos;
  private LocalDate dataRealizacao;
}
