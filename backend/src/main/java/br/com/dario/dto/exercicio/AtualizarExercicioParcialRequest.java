package br.com.dario.dto.exercicio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;

@Getter
public class AtualizarExercicioParcialRequest {

  private String nome;
  private String descricao;
  private String categoria;
  private Integer duracaoMinutos;
  private String dificuldade;
  private String materiais;
  private String regiaoCorporal;
  private String videoUrl;
  private String visibilidade;

  private boolean nomePresente;
  private boolean descricaoPresente;
  private boolean categoriaPresente;
  private boolean duracaoMinutosPresente;
  private boolean dificuldadePresente;
  private boolean materiaisPresente;
  private boolean regiaoCorporalPresente;
  private boolean videoUrlPresente;
  private boolean visibilidadePresente;

  @JsonSetter("nome")
  public void setNome(String nome) {
    this.nome = nome;
    this.nomePresente = true;
  }

  @JsonSetter("descricao")
  public void setDescricao(String descricao) {
    this.descricao = descricao;
    this.descricaoPresente = true;
  }

  @JsonSetter("categoria")
  public void setCategoria(String categoria) {
    this.categoria = categoria;
    this.categoriaPresente = true;
  }

  @JsonSetter("duracaoMinutos")
  public void setDuracaoMinutos(Integer duracaoMinutos) {
    this.duracaoMinutos = duracaoMinutos;
    this.duracaoMinutosPresente = true;
  }

  @JsonSetter("dificuldade")
  public void setDificuldade(String dificuldade) {
    this.dificuldade = dificuldade;
    this.dificuldadePresente = true;
  }

  @JsonSetter("materiais")
  public void setMateriais(String materiais) {
    this.materiais = materiais;
    this.materiaisPresente = true;
  }

  @JsonSetter("regiaoCorporal")
  public void setRegiaoCorporal(String regiaoCorporal) {
    this.regiaoCorporal = regiaoCorporal;
    this.regiaoCorporalPresente = true;
  }

  @JsonSetter("videoUrl")
  public void setVideoUrl(String videoUrl) {
    this.videoUrl = videoUrl;
    this.videoUrlPresente = true;
  }

  @JsonSetter("visibilidade")
  public void setVisibilidade(String visibilidade) {
    this.visibilidade = visibilidade;
    this.visibilidadePresente = true;
  }

  @AssertTrue(message = "O nome deve ser informado e ter até 120 caracteres.")
  @JsonIgnore
  public boolean isNomeValido() {
    return !nomePresente || (nome != null && !nome.isBlank() && nome.length() <= 120);
  }

  @AssertTrue(message = "A descrição deve ser informada.")
  @JsonIgnore
  public boolean isDescricaoValida() {
    return !descricaoPresente || (descricao != null && !descricao.isBlank());
  }

  @AssertTrue(message = "A categoria deve ser informada e ter até 40 caracteres.")
  @JsonIgnore
  public boolean isCategoriaValida() {
    return !categoriaPresente
        || (categoria != null && !categoria.isBlank() && categoria.length() <= 40);
  }

  @AssertTrue(message = "A duração deve ser maior que zero.")
  @JsonIgnore
  public boolean isDuracaoMinutosValida() {
    return !duracaoMinutosPresente || (duracaoMinutos != null && duracaoMinutos > 0);
  }

  @AssertTrue(message = "A dificuldade deve ser INICIANTE, INTERMEDIARIO ou AVANCADO.")
  @JsonIgnore
  public boolean isDificuldadeValida() {
    return !dificuldadePresente
        || ("INICIANTE".equals(dificuldade)
            || "INTERMEDIARIO".equals(dificuldade)
            || "AVANCADO".equals(dificuldade));
  }

  @AssertTrue(message = "A região corporal deve ser informada e ter até 80 caracteres.")
  @JsonIgnore
  public boolean isRegiaoCorporalValida() {
    return !regiaoCorporalPresente
        || (regiaoCorporal != null && !regiaoCorporal.isBlank() && regiaoCorporal.length() <= 80);
  }

  @AssertTrue(message = "O vídeo deve ter até 500 caracteres.")
  @JsonIgnore
  public boolean isVideoUrlValido() {
    return !videoUrlPresente || videoUrl == null || videoUrl.length() <= 500;
  }

  @AssertTrue(message = "A visibilidade deve ser PUBLICO ou PRIVADO.")
  @JsonIgnore
  public boolean isVisibilidadeValida() {
    return !visibilidadePresente
        || ("PUBLICO".equals(visibilidade) || "PRIVADO".equals(visibilidade));
  }
}
