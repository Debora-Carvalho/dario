package br.com.dario.model;

import br.com.dario.enums.TipoEtapaEducativa;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "etapa_educativa",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_etapa_educativa_id_conteudo",
          columnNames = {"id", "conteudo_id"}),
      @UniqueConstraint(
          name = "uq_etapa_educativa_ordem",
          columnNames = {"conteudo_id", "ordem"})
    })
@Getter
@Setter
@NoArgsConstructor
public class EtapaEducativa {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "conteudo_id", nullable = false)
  private ConteudoEducativo conteudo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TipoEtapaEducativa tipo;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String texto;

  @Column(nullable = false)
  private Integer ordem;

  @Column(name = "proxima_etapa_id")
  private Integer proximaEtapaId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumns({
    @JoinColumn(
        name = "proxima_etapa_id",
        referencedColumnName = "id",
        insertable = false,
        updatable = false),
    @JoinColumn(
        name = "conteudo_id",
        referencedColumnName = "conteudo_id",
        insertable = false,
        updatable = false)
  })
  private EtapaEducativa proximaEtapa;

  public EtapaEducativa(
      ConteudoEducativo conteudo, TipoEtapaEducativa tipo, String texto, Integer ordem) {

    this.conteudo = conteudo;
    this.tipo = tipo;
    this.texto = texto;
    this.ordem = ordem;
  }

  public void definirProximaEtapa(EtapaEducativa proximaEtapa) {
    this.proximaEtapa = proximaEtapa;
    this.proximaEtapaId = proximaEtapa != null ? proximaEtapa.getId() : null;
  }
}
