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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercicio")
@Getter
@Setter
@NoArgsConstructor
public class Exercicio {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_id")
  private Usuario usuario;

  @Column(nullable = false, length = 120)
  private String nome;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Column(nullable = false, length = 40)
  private String categoria;

  @Column(name = "duracao_minutos", nullable = false)
  private Integer duracaoMinutos;

  @Column(nullable = false, length = 20)
  private String dificuldade;

  @Column(columnDefinition = "TEXT")
  private String materiais;

  @Column(name = "regiao_corporal", nullable = false, length = 80)
  private String regiaoCorporal;

  @Column(name = "video_url", length = 500)
  private String videoUrl;

  @Column(nullable = false, length = 10)
  private String visibilidade = "PUBLICO";

  @Column(nullable = false)
  private Boolean ativo = true;

  public Exercicio(
      Usuario usuario,
      String nome,
      String descricao,
      String categoria,
      Integer duracaoMinutos,
      String dificuldade,
      String materiais,
      String regiaoCorporal,
      String videoUrl,
      String visibilidade) {

    this.usuario = usuario;
    this.nome = nome;
    this.descricao = descricao;
    this.categoria = categoria;
    this.duracaoMinutos = duracaoMinutos;
    this.dificuldade = dificuldade;
    this.materiais = materiais;
    this.regiaoCorporal = regiaoCorporal;
    this.videoUrl = videoUrl;
    this.visibilidade = visibilidade;
    this.ativo = true;
  }
}
