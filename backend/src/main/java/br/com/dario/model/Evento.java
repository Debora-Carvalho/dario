package br.com.dario.model;

import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "evento")
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Evento {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private CategoriaEvento categoria;

  @Column(nullable = false)
  private LocalDate data;

  @Column(nullable = false)
  private LocalTime horario;

  @Column(name = "local_evento", nullable = false, length = 200)
  private String localEvento;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private VisibilidadeEvento visibilidade = VisibilidadeEvento.PRIVADO;

  @Column(nullable = false)
  private Boolean ativo = true;

  public Evento(
      Usuario usuario,
      String titulo,
      String descricao,
      CategoriaEvento categoria,
      LocalDate data,
      LocalTime horario,
      String localEvento,
      VisibilidadeEvento visibilidade) {

    this.usuario = usuario;
    this.titulo = titulo;
    this.descricao = descricao;
    this.categoria = categoria;
    this.data = data;
    this.horario = horario;
    this.localEvento = localEvento;
    this.visibilidade = visibilidade != null ? visibilidade : VisibilidadeEvento.PRIVADO;
    this.ativo = true;
  }
}
