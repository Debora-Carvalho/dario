package br.com.dario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "meditacao")
@Getter
@Setter
@NoArgsConstructor
public class Meditacao {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Column(name = "duracao_minutos", nullable = false)
  private Integer duracaoMinutos;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String instrucao;

  @Column(nullable = false)
  private Boolean ativa = true;
}
