package br.com.dario.model;

import br.com.dario.enums.StatusSessaoEducativa;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sessao_educativa")
@Getter
@Setter
@NoArgsConstructor
public class SessaoEducativa {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "conteudo_id", nullable = false)
  private ConteudoEducativo conteudo;

  @Column(name = "etapa_atual_id")
  private Integer etapaAtualId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumns({
    @JoinColumn(
        name = "etapa_atual_id",
        referencedColumnName = "id",
        insertable = false,
        updatable = false),
    @JoinColumn(
        name = "conteudo_id",
        referencedColumnName = "conteudo_id",
        insertable = false,
        updatable = false)
  })
  private EtapaEducativa etapaAtual;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private StatusSessaoEducativa status = StatusSessaoEducativa.EM_ANDAMENTO;

  @Column(name = "xp_concedido", nullable = false)
  private Boolean xpConcedido = false;

  @Column(name = "iniciada_em", nullable = false)
  private OffsetDateTime iniciadaEm;

  @Column(name = "concluida_em")
  private OffsetDateTime concluidaEm;

  @PrePersist
  protected void prePersist() {
    if (status == null) {
      status = StatusSessaoEducativa.EM_ANDAMENTO;
    }

    if (xpConcedido == null) {
      xpConcedido = false;
    }

    if (iniciadaEm == null) {
      iniciadaEm = OffsetDateTime.now();
    }
  }

  public SessaoEducativa(Usuario usuario, ConteudoEducativo conteudo, EtapaEducativa etapaAtual) {
    this.usuario = usuario;
    this.conteudo = conteudo;
    definirEtapaAtual(etapaAtual);
    this.status = StatusSessaoEducativa.EM_ANDAMENTO;
    this.xpConcedido = false;
  }

  public void definirEtapaAtual(EtapaEducativa etapaAtual) {
    this.etapaAtual = etapaAtual;
    this.etapaAtualId = etapaAtual != null ? etapaAtual.getId() : null;
  }
}
