package br.com.dario.model;

import br.com.dario.enums.StatusMissao;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "usuario_missao",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_usuario_missao_dia",
          columnNames = {"usuario_id", "data_atribuicao", "missao_id"})
    })
@Getter
@Setter
@NoArgsConstructor
public class UsuarioMissao {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "missao_id", nullable = false)
  private Missao missao;

  @Column(name = "data_atribuicao", nullable = false)
  private LocalDate dataAtribuicao;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private StatusMissao status = StatusMissao.PENDENTE;

  @PrePersist
  protected void prePersist() {
    if (dataAtribuicao == null) {
      dataAtribuicao = LocalDate.now();
    }

    if (status == null) {
      status = StatusMissao.PENDENTE;
    }
  }

  public UsuarioMissao(Usuario usuario, Missao missao) {
    this.usuario = usuario;
    this.missao = missao;
  }
}
