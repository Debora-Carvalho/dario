package br.com.dario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario_dia_atividade")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioDiaAtividade {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Column(name = "data_atividade", nullable = false)
  private LocalDate dataAtividade;

  public UsuarioDiaAtividade(Usuario usuario, LocalDate dataAtividade) {
    this.usuario = usuario;
    this.dataAtividade = dataAtividade;
  }
}
