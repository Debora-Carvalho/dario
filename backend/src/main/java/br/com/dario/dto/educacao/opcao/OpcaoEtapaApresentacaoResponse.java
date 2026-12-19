package br.com.dario.dto.educacao.opcao;

import br.com.dario.model.OpcaoEtapa;

public record OpcaoEtapaApresentacaoResponse(Integer id, String texto) {

  public static OpcaoEtapaApresentacaoResponse fromEntity(OpcaoEtapa opcao) {

    return new OpcaoEtapaApresentacaoResponse(opcao.getId(), opcao.getTexto());
  }
}
