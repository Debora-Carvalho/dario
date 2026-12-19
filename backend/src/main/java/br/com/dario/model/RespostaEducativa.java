package br.com.dario.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "resposta_educativa",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_resposta_educativa_sessao_etapa",
          columnNames = {"sessao_id", "etapa_id"})
    })
@Getter
@Setter
@NoArgsConstructor
public class RespostaEducativa {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "sessao_id", nullable = false)
  private SessaoEducativa sessao;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "etapa_id", nullable = false)
  private EtapaEducativa etapa;

  @Column(name = "opcao_id", nullable = false)
  private Integer opcaoId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumns({
    @JoinColumn(
        name = "opcao_id",
        referencedColumnName = "id",
        insertable = false,
        updatable = false),
    @JoinColumn(
        name = "etapa_id",
        referencedColumnName = "etapa_id",
        insertable = false,
        updatable = false)
  })
  private OpcaoEtapa opcao;

  @Column(name = "respondida_em", nullable = false)
  private OffsetDateTime respondidaEm;

  @PrePersist
  protected void prePersist() {
    if (respondidaEm == null) {
      respondidaEm = OffsetDateTime.now();
    }
  }

  public RespostaEducativa(SessaoEducativa sessao, EtapaEducativa etapa, OpcaoEtapa opcao) {
    this.sessao = sessao;
    this.etapa = etapa;
    definirOpcao(opcao);
  }

  public void definirOpcao(OpcaoEtapa opcao) {
    this.opcao = opcao;
    this.opcaoId = opcao != null ? opcao.getId() : null;
  }
}
