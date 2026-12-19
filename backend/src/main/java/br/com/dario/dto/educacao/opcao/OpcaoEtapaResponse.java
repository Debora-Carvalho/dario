package br.com.dario.dto.educacao.opcao;

import br.com.dario.model.OpcaoEtapa;

public record OpcaoEtapaResponse(
    Integer id,
    Integer etapaId,
    String texto,
    Boolean correta,
    String explicacao,
    Integer proximaEtapaId) {

  public static OpcaoEtapaResponse fromEntity(OpcaoEtapa opcao) {
    return new OpcaoEtapaResponse(
        opcao.getId(),
        opcao.getEtapa().getId(),
        opcao.getTexto(),
        opcao.getCorreta(),
        opcao.getExplicacao(),
        opcao.getProximaEtapaId());
  }
}
