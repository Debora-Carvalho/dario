package br.com.dario.dto.educacao.conteudo;

import br.com.dario.enums.TipoConteudoEducativo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;

@Getter
public class AtualizarConteudoEducativoParcialRequest {

  private String titulo;
  private boolean tituloEnviado;

  private String descricao;
  private boolean descricaoEnviada;

  private String categoria;
  private boolean categoriaEnviada;

  private TipoConteudoEducativo tipo;
  private boolean tipoEnviado;

  private String fonte;
  private boolean fonteEnviada;

  private String urlFonte;
  private boolean urlFonteEnviada;

  private Boolean disponivel;
  private boolean disponivelEnviado;

  @JsonSetter("titulo")
  public void setTitulo(String titulo) {
    this.titulo = titulo;
    this.tituloEnviado = true;
  }

  @JsonSetter("descricao")
  public void setDescricao(String descricao) {
    this.descricao = descricao;
    this.descricaoEnviada = true;
  }

  @JsonSetter("categoria")
  public void setCategoria(String categoria) {
    this.categoria = categoria;
    this.categoriaEnviada = true;
  }

  @JsonSetter("tipo")
  public void setTipo(TipoConteudoEducativo tipo) {
    this.tipo = tipo;
    this.tipoEnviado = true;
  }

  @JsonSetter("fonte")
  public void setFonte(String fonte) {
    this.fonte = fonte;
    this.fonteEnviada = true;
  }

  @JsonSetter("urlFonte")
  public void setUrlFonte(String urlFonte) {
    this.urlFonte = urlFonte;
    this.urlFonteEnviada = true;
  }

  @JsonSetter("disponivel")
  public void setDisponivel(Boolean disponivel) {
    this.disponivel = disponivel;
    this.disponivelEnviado = true;
  }

  @JsonIgnore
  @AssertTrue(message = "O título não pode ser nulo ou vazio.")
  public boolean isTituloValido() {
    return !tituloEnviado || (titulo != null && !titulo.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "A descrição não pode ser nula ou vazia.")
  public boolean isDescricaoValida() {
    return !descricaoEnviada || (descricao != null && !descricao.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "A categoria não pode ser nula ou vazia.")
  public boolean isCategoriaValida() {
    return !categoriaEnviada || (categoria != null && !categoria.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "O tipo do conteúdo não pode ser nulo.")
  public boolean isTipoValido() {
    return !tipoEnviado || tipo != null;
  }

  @JsonIgnore
  @AssertTrue(message = "A disponibilidade não pode ser nula.")
  public boolean isDisponibilidadeValida() {
    return !disponivelEnviado || disponivel != null;
  }

  @JsonIgnore
  @AssertTrue(message = "O título deve ter no máximo 120 caracteres.")
  public boolean isTamanhoTituloValido() {
    return !tituloEnviado || titulo == null || titulo.length() <= 120;
  }

  @JsonIgnore
  @AssertTrue(message = "A categoria deve ter no máximo 40 caracteres.")
  public boolean isTamanhoCategoriaValido() {
    return !categoriaEnviada || categoria == null || categoria.length() <= 40;
  }

  @JsonIgnore
  @AssertTrue(message = "A fonte deve ter no máximo 150 caracteres.")
  public boolean isTamanhoFonteValido() {
    return !fonteEnviada || fonte == null || fonte.length() <= 150;
  }
}
