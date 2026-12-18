package br.com.dario.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, length = 120)
  private String nome;

  @Column(nullable = false, unique = true, length = 180)
  private String email;

  @Column(nullable = false, length = 255)
  private String senha;

  @Column(name = "data_nascimento", nullable = false)
  private LocalDate dataNascimento;

  @Column(length = 9)
  private String cep;

  @Column(length = 2)
  private String estado;

  @Column(length = 120)
  private String cidade;

  @Column(name = "latitude")
  private Double latitude;

  @Column(name = "longitude")
  private Double longitude;

  @Column(length = 30)
  private String genero;

  @Column(name = "avatar_id", length = 50)
  private String avatarId;

  @Column(name = "is_admin", nullable = false)
  private boolean isAdmin = false;

  @Column(name = "criado_em", nullable = false, updatable = false)
  private LocalDate criadoEm;

  protected Usuario() {}

  public Usuario(String nome, String email, String senha, LocalDate dataNascimento) {
    this.nome = nome;
    this.email = email;
    this.senha = senha;
    this.dataNascimento = dataNascimento;
  }

  @PrePersist
  protected void prePersist() {
    if (criadoEm == null) {
      criadoEm = LocalDate.now();
    }
  }
}
