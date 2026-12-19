package br.com.dario.dto.educacao.etapa;

import br.com.dario.enums.TipoEtapaEducativa;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;

@Getter
public class AtualizarEtapaEducativaParcialRequest {

  private TipoEtapaEducativa tipo;
  private boolean tipoEnviado;

  private String texto;
  private boolean textoEnviado;

  private Integer ordem;
  private boolean ordemEnviada;

  private Integer proximaEtapaId;
  private boolean proximaEtapaEnviada;

  @JsonSetter("tipo")
  public void setTipo(TipoEtapaEducativa tipo) {
    this.tipo = tipo;
    this.tipoEnviado = true;
  }

  @JsonSetter("texto")
  public void setTexto(String texto) {
    this.texto = texto;
    this.textoEnviado = true;
  }

  @JsonSetter("ordem")
  public void setOrdem(Integer ordem) {
    this.ordem = ordem;
    this.ordemEnviada = true;
  }

  @JsonSetter("proximaEtapaId")
  public void setProximaEtapaId(Integer proximaEtapaId) {
    this.proximaEtapaId = proximaEtapaId;
    this.proximaEtapaEnviada = true;
  }

  @JsonIgnore
  @AssertTrue(message = "O tipo da etapa não pode ser nulo.")
  public boolean isTipoValido() {
    return !tipoEnviado || tipo != null;
  }

  @JsonIgnore
  @AssertTrue(message = "O texto da etapa não pode ser nulo ou vazio.")
  public boolean isTextoValido() {
    return !textoEnviado || (texto != null && !texto.isBlank());
  }

  @JsonIgnore
  @AssertTrue(message = "A ordem deve ser maior que zero.")
  public boolean isOrdemValida() {
    return !ordemEnviada || (ordem != null && ordem > 0);
  }

  @JsonIgnore
  @AssertTrue(message = "O ID da próxima etapa deve ser positivo.")
  public boolean isProximaEtapaValida() {
    return !proximaEtapaEnviada || proximaEtapaId == null || proximaEtapaId > 0;
  }
}
