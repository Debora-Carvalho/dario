package br.com.dario.enums;

public enum Sentimento {
  FELIZ("Feliz"),
  TRISTE("Triste"),
  COM_RAIVA("Com raiva"),
  ANSIOSO("Ansioso"),
  AGRADECIDO("Agradecido"),
  DOENTE("Doente"),
  MEDROSO("Medroso"),
  CALMO("Calmo"),
  CORAJOSO("Corajoso"),
  CONFIANTE("Confiante"),
  CANSADO("Cansado"),
  ANIMADO("Animado"),
  SOZINHO("Sozinho"),
  CONFUSO("Confuso"),
  TRANQUILO("Tranquilo"),
  INDIFERENTE("Indiferente");

  private final String label;

  Sentimento(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }

  public TipoSentimento getTipo() {
    return switch (this) {
      case FELIZ, AGRADECIDO, CALMO, CORAJOSO, CONFIANTE, ANIMADO, TRANQUILO ->
          TipoSentimento.POSITIVO;
      case TRISTE, COM_RAIVA, ANSIOSO, DOENTE, MEDROSO, CANSADO, SOZINHO, CONFUSO ->
          TipoSentimento.NEGATIVO;
      case INDIFERENTE -> TipoSentimento.NEUTRO;
    };
  }
}
