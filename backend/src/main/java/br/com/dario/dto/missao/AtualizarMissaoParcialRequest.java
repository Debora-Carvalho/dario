package br.com.dario.dto.missao;

import br.com.dario.enums.CategoriaMissao;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class AtualizarMissaoParcialRequest {

  @Size(max = 120)
  private String titulo;

  private String descricao;

  private CategoriaMissao categoria;

  @Min(5)
  @Max(20)
  private Integer xp;

  private Boolean disponivel;

  private boolean tituloEnviado;
  private boolean descricaoEnviada;
  private boolean categoriaEnviada;
  private boolean xpEnviado;
  private boolean disponivelEnviado;

  @JsonSetter("titulo")
  public void setTitulo(String titulo) {
    this.tituloEnviado = true;
    this.titulo = titulo;
  }

  @JsonSetter("descricao")
  public void setDescricao(String descricao) {
    this.descricaoEnviada = true;
    this.descricao = descricao;
  }

  @JsonSetter("categoria")
  public void setCategoria(CategoriaMissao categoria) {
    this.categoriaEnviada = true;
    this.categoria = categoria;
  }

  @JsonSetter("xp")
  public void setXp(Integer xp) {
    this.xpEnviado = true;
    this.xp = xp;
  }

  @JsonSetter("disponivel")
  public void setDisponivel(Boolean disponivel) {
    this.disponivelEnviado = true;
    this.disponivel = disponivel;
  }

  @JsonIgnore
  @AssertTrue(message = "O titulo nao pode ser vazio.")
  public boolean isTituloValido() {
    return !tituloEnviado || (titulo != null && !titulo.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "A descricao nao pode ser vazia.")
  public boolean isDescricaoValida() {
    return !descricaoEnviada || (descricao != null && !descricao.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "A categoria nao pode ser nula.")
  public boolean isCategoriaValida() {
    return !categoriaEnviada || categoria != null;
  }

  @JsonIgnore
  @AssertTrue(message = "O XP deve estar entre 5 e 20.")
  public boolean isXpValido() {
    return !xpEnviado || (xp != null && xp >= 5 && xp <= 20);
  }

  @JsonIgnore
  @AssertTrue(message = "A disponibilidade nao pode ser nula.")
  public boolean isDisponivelValido() {
    return !disponivelEnviado || disponivel != null;
  }
}
