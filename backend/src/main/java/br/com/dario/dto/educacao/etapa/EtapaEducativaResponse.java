package br.com.dario.dto.educacao.etapa;

import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.model.EtapaEducativa;

public record EtapaEducativaResponse(
    Integer id,
    Integer conteudoId,
    TipoEtapaEducativa tipo,
    String texto,
    Integer ordem,
    Integer proximaEtapaId) {

  public static EtapaEducativaResponse fromEntity(EtapaEducativa etapa) {
    return new EtapaEducativaResponse(
        etapa.getId(),
        etapa.getConteudo().getId(),
        etapa.getTipo(),
        etapa.getTexto(),
        etapa.getOrdem(),
        etapa.getProximaEtapaId());
  }
}
