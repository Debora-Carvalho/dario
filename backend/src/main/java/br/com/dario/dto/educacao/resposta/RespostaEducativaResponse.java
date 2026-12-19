package br.com.dario.dto.educacao.resposta;

import br.com.dario.model.RespostaEducativa;
import java.time.OffsetDateTime;

public record RespostaEducativaResponse(
    Integer id,
    Integer sessaoId,
    Integer etapaId,
    Integer opcaoId,
    String opcaoSelecionada,
    Boolean correta,
    String explicacao,
    Integer proximaEtapaId,
    OffsetDateTime respondidaEm) {

  public static RespostaEducativaResponse fromEntity(RespostaEducativa resposta) {

    return new RespostaEducativaResponse(
        resposta.getId(),
        resposta.getSessao().getId(),
        resposta.getEtapa().getId(),
        resposta.getOpcaoId(),
        resposta.getOpcao().getTexto(),
        resposta.getOpcao().getCorreta(),
        resposta.getOpcao().getExplicacao(),
        resposta.getOpcao().getProximaEtapaId(),
        resposta.getRespondidaEm());
  }
}
