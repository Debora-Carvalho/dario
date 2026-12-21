package br.com.dario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "atividade_fisica")
@Getter
@Setter
@NoArgsConstructor
public class AtividadeFisica {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "exercicio_id", nullable = false)
  private Exercicio exercicio;

  @Column(name = "duracao_minutos", nullable = false)
  private Integer duracaoMinutos;

  @Column(name = "data_registro", nullable = false)
  private OffsetDateTime dataRegistro;

  public AtividadeFisica(
      Usuario usuario, Exercicio exercicio, Integer duracaoMinutos, OffsetDateTime dataRegistro) {
    this.usuario = usuario;
    this.exercicio = exercicio;
    this.duracaoMinutos = duracaoMinutos;
    this.dataRegistro = dataRegistro;
  }
}
