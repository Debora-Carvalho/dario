package br.com.dario.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "opcao_etapa",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_opcao_etapa_id_etapa",
          columnNames = {"id", "etapa_id"})
    })
@Getter
@Setter
@NoArgsConstructor
public class OpcaoEtapa {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "etapa_id", nullable = false)
  private EtapaEducativa etapa;

  @Column(nullable = false, length = 255)
  private String texto;

  @Column(nullable = false)
  private Boolean correta = false;

  @Column(columnDefinition = "TEXT")
  private String explicacao;

  @Column(name = "proxima_etapa_id")
  private Integer proximaEtapaId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "proxima_etapa_id", insertable = false, updatable = false)
  private EtapaEducativa proximaEtapa;

  @PrePersist
  protected void prePersist() {
    if (correta == null) {
      correta = false;
    }
  }

  public void definirProximaEtapa(EtapaEducativa proximaEtapa) {
    this.proximaEtapa = proximaEtapa;
    this.proximaEtapaId = proximaEtapa != null ? proximaEtapa.getId() : null;
  }

  public OpcaoEtapa(
      EtapaEducativa etapa,
      String texto,
      Boolean correta,
      String explicacao,
      EtapaEducativa proximaEtapa) {

    this.etapa = etapa;
    this.texto = texto;
    this.correta = correta != null ? correta : false;
    this.explicacao = explicacao;
    definirProximaEtapa(proximaEtapa);
  }
}
