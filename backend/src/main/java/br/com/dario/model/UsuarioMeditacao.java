package br.com.dario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario_meditacao")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioMeditacao {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "meditacao_id", nullable = false)
  private Meditacao meditacao;

  @Column(name = "data_realizacao", nullable = false)
  private LocalDate dataRealizacao;

  @PrePersist
  protected void prePersist() {
    if (dataRealizacao == null) {
      dataRealizacao = LocalDate.now();
    }
  }
}
