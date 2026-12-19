package br.com.dario.model;

import br.com.dario.enums.CategoriaMissao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "missao")
@Getter
@Setter
@NoArgsConstructor
public class Missao {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private CategoriaMissao categoria;

  @Column(nullable = false)
  private Integer xp;

  @Column(nullable = false)
  private Boolean disponivel = true;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_id")
  private Usuario usuario;

  public Missao(String titulo, String descricao, CategoriaMissao categoria, Integer xp) {
    this.titulo = titulo;
    this.descricao = descricao;
    this.categoria = categoria;
    this.xp = xp;
  }
}
