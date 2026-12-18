package br.com.dario.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "campanha")
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Campanha {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Column(nullable = false, length = 60)
  private String categoria;

  @Column(nullable = false)
  private Boolean recorrente = false;

  @Column(name = "mes_inicio")
  private Integer mesInicio;

  @Column(name = "dia_inicio")
  private Integer diaInicio;

  @Column(name = "mes_fim")
  private Integer mesFim;

  @Column(name = "dia_fim")
  private Integer diaFim;

  @Column(name = "data_inicio")
  private LocalDate dataInicio;

  @Column(name = "data_fim")
  private LocalDate dataFim;

  @Column(name = "cor_faixa", nullable = false, length = 7)
  private String corFaixa;

  @Column(nullable = false)
  private Boolean ativa = true;

  public Campanha(
      String titulo,
      String descricao,
      String categoria,
      Boolean recorrente,
      Integer mesInicio,
      Integer diaInicio,
      Integer mesFim,
      Integer diaFim,
      LocalDate dataInicio,
      LocalDate dataFim,
      String corFaixa) {

    this.titulo = titulo;
    this.descricao = descricao;
    this.categoria = categoria;
    this.recorrente = recorrente != null && recorrente;
    this.mesInicio = mesInicio;
    this.diaInicio = diaInicio;
    this.mesFim = mesFim;
    this.diaFim = diaFim;
    this.dataInicio = dataInicio;
    this.dataFim = dataFim;
    this.corFaixa = corFaixa;
    this.ativa = true;
  }
}
