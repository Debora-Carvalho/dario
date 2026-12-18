package br.com.dario.dto.meditacao;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MeditacaoResponse {

  private Integer id;
  private String titulo;
  private String descricao;
  private Integer duracaoMinutos;
  private String instrucao;
  private Boolean ativa;
}
