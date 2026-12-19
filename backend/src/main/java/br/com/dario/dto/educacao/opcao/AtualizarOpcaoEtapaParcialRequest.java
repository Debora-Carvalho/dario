package br.com.dario.dto.educacao.opcao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;

@Getter
public class AtualizarOpcaoEtapaParcialRequest {

  private String texto;
  private boolean textoEnviado;

  private Boolean correta;
  private boolean corretaEnviada;

  private String explicacao;
  private boolean explicacaoEnviada;

  private Integer proximaEtapaId;
  private boolean proximaEtapaEnviada;

  @JsonSetter("texto")
  public void setTexto(String texto) {
    this.texto = texto;
    this.textoEnviado = true;
  }

  @JsonSetter("correta")
  public void setCorreta(Boolean correta) {
    this.correta = correta;
    this.corretaEnviada = true;
  }

  @JsonSetter("explicacao")
  public void setExplicacao(String explicacao) {
    this.explicacao = explicacao;
    this.explicacaoEnviada = true;
  }

  @JsonSetter("proximaEtapaId")
  public void setProximaEtapaId(Integer proximaEtapaId) {
    this.proximaEtapaId = proximaEtapaId;
    this.proximaEtapaEnviada = true;
  }

  @JsonIgnore
  @AssertTrue(message = "O texto da opção não pode ser nulo ou vazio.")
  public boolean isTextoValido() {
    return !textoEnviado || (texto != null && !texto.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "O texto deve ter no máximo 255 caracteres.")
  public boolean isTamanhoTextoValido() {
    return !textoEnviado || texto == null || texto.length() <= 255;
  }

  @JsonIgnore
  @AssertTrue(message = "A opção correta não pode ser nula.")
  public boolean isCorretaValida() {
    return !corretaEnviada || correta != null;
  }

  @JsonIgnore
  @AssertTrue(message = "O ID da próxima etapa deve ser positivo.")
  public boolean isProximaEtapaValida() {
    return !proximaEtapaEnviada || proximaEtapaId == null || proximaEtapaId > 0;
  }
}
