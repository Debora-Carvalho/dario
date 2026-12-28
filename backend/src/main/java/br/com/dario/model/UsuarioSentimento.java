package br.com.dario.model;

import br.com.dario.enums.Sentimento;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "usuario_sentimento",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_usuario_sentimento_usuario_data",
            columnNames = {"usuario_id", "data_registro"}))
@Getter
@Setter
@NoArgsConstructor
public class UsuarioSentimento {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private Sentimento sentimento;

  @Column(name = "data_registro", nullable = false)
  private LocalDate dataRegistro;

  @Column(name = "atualizado_em", nullable = false)
  private OffsetDateTime atualizadoEm;

  @PrePersist
  protected void prePersist() {
    atualizadoEm = OffsetDateTime.now();
  }

  @PreUpdate
  protected void preUpdate() {
    atualizadoEm = OffsetDateTime.now();
  }

  public UsuarioSentimento(Usuario usuario, Sentimento sentimento, LocalDate dataRegistro) {
    this.usuario = usuario;
    this.sentimento = sentimento;
    this.dataRegistro = dataRegistro;
  }
}
