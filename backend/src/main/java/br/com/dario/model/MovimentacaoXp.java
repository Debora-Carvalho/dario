package br.com.dario.model;

import br.com.dario.enums.OrigemXp;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "movimentacao_xp",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_movimentacao_xp_origem_referencia",
          columnNames = {"origem", "referencia_id"})
    },
    indexes = {
      @Index(name = "idx_movimentacao_xp_usuario_data", columnList = "usuario_id,data_registro")
    })
@Getter
@Setter
@NoArgsConstructor
public class MovimentacaoXp {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private OrigemXp origem;

  @Column(name = "referencia_id", nullable = false)
  private Integer referenciaId;

  @Column(nullable = false)
  private Integer xp;

  @Column(nullable = false)
  private boolean ativo = true;

  @Column(name = "data_registro", nullable = false)
  private OffsetDateTime dataRegistro;

  @PrePersist
  protected void prePersist() {
    if (dataRegistro == null) {
      dataRegistro = OffsetDateTime.now();
    }
  }

  public MovimentacaoXp(Usuario usuario, OrigemXp origem, Integer referenciaId, Integer xp) {
    this.usuario = usuario;
    this.origem = origem;
    this.referenciaId = referenciaId;
    this.xp = xp;
    this.ativo = true;
  }
}
