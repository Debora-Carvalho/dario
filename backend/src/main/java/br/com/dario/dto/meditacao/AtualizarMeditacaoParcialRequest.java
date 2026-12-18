package br.com.dario.dto.meditacao;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;

@Getter
public class AtualizarMeditacaoParcialRequest {

  private String titulo;
  private String descricao;
  private Integer duracaoMinutos;
  private String instrucao;
  private Boolean ativa;

  private boolean tituloPresente;
  private boolean descricaoPresente;
  private boolean duracaoMinutosPresente;
  private boolean instrucaoPresente;
  private boolean ativaPresente;

  @JsonSetter("titulo")
  public void setTitulo(String titulo) {
    this.tituloPresente = true;
    this.titulo = titulo;
  }

  @JsonSetter("descricao")
  public void setDescricao(String descricao) {
    this.descricaoPresente = true;
    this.descricao = descricao;
  }

  @JsonSetter("duracaoMinutos")
  public void setDuracaoMinutos(Integer duracaoMinutos) {
    this.duracaoMinutosPresente = true;
    this.duracaoMinutos = duracaoMinutos;
  }

  @JsonSetter("instrucao")
  public void setInstrucao(String instrucao) {
    this.instrucaoPresente = true;
    this.instrucao = instrucao;
  }

  @JsonSetter("ativa")
  public void setAtiva(Boolean ativa) {
    this.ativaPresente = true;
    this.ativa = ativa;
  }

  @AssertTrue(message = "Informe pelo menos um campo para atualização.")
  public boolean isAlgumCampoInformado() {
    return tituloPresente
        || descricaoPresente
        || duracaoMinutosPresente
        || instrucaoPresente
        || ativaPresente;
  }

  @AssertTrue(message = "O título não pode ser vazio.")
  public boolean isTituloValido() {
    return !tituloPresente || (titulo != null && !titulo.isBlank() && titulo.length() <= 120);
  }

  @AssertTrue(message = "A descrição não pode ser vazia.")
  public boolean isDescricaoValida() {
    return !descricaoPresente || (descricao != null && !descricao.isBlank());
  }

  @AssertTrue(message = "A duração deve ser maior que zero.")
  public boolean isDuracaoMinutosValida() {
    return !duracaoMinutosPresente || (duracaoMinutos != null && duracaoMinutos > 0);
  }

  @AssertTrue(message = "A instrução não pode ser vazia.")
  public boolean isInstrucaoValida() {
    return !instrucaoPresente || (instrucao != null && !instrucao.isBlank());
  }

  @AssertTrue(message = "O status de atividade não pode ser nulo.")
  public boolean isAtivaValida() {
    return !ativaPresente || ativa != null;
  }
}
