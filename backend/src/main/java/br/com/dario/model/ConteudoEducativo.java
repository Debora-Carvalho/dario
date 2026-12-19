package br.com.dario.model;

import br.com.dario.enums.TipoConteudoEducativo;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "conteudo_educativo")
@Getter
@Setter
@NoArgsConstructor
public class ConteudoEducativo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String descricao;

  @Column(nullable = false, length = 40)
  private String categoria;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private TipoConteudoEducativo tipo;

  @Column(length = 150)
  private String fonte;

  @Column(name = "url_fonte", columnDefinition = "TEXT")
  private String urlFonte;

  @Column(nullable = false)
  private Boolean disponivel = true;

  @Column(name = "criado_em", nullable = false)
  private OffsetDateTime criadoEm;

  @PrePersist
  protected void prePersist() {
    if (criadoEm == null) {
      criadoEm = OffsetDateTime.now();
    }

    if (disponivel == null) {
      disponivel = true;
    }
  }

  public ConteudoEducativo(
      String titulo,
      String descricao,
      String categoria,
      TipoConteudoEducativo tipo,
      String fonte,
      String urlFonte) {

    this.titulo = titulo;
    this.descricao = descricao;
    this.categoria = categoria;
    this.tipo = tipo;
    this.fonte = fonte;
    this.urlFonte = urlFonte;
    this.disponivel = true;
  }
}
