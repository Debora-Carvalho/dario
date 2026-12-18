package br.com.dario.dto.campanha;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CampanhaResponse {

  private Integer id;
  private String titulo;
  private String descricao;
  private String categoria;
  private Boolean recorrente;
  private Integer mesInicio;
  private Integer diaInicio;
  private Integer mesFim;
  private Integer diaFim;
  private LocalDate dataInicio;
  private LocalDate dataFim;
  private String corFaixa;
  private Boolean ativa;
}
