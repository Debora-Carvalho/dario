package br.com.dario.dto.educacao.sessao;

import br.com.dario.dto.educacao.etapa.EtapaEducativaResponse;
import br.com.dario.dto.educacao.opcao.OpcaoEtapaApresentacaoResponse;
import br.com.dario.enums.StatusSessaoEducativa;
import br.com.dario.model.SessaoEducativa;
import java.time.OffsetDateTime;
import java.util.List;

public record SessaoEducativaResponse(
    Integer id,
    Integer conteudoId,
    String tituloConteudo,
    EtapaEducativaResponse etapaAtual,
    List<OpcaoEtapaApresentacaoResponse> opcoes,
    StatusSessaoEducativa status,
    Boolean xpConcedido,
    OffsetDateTime iniciadaEm,
    OffsetDateTime concluidaEm) {

  public static SessaoEducativaResponse fromEntity(
      SessaoEducativa sessao, List<OpcaoEtapaApresentacaoResponse> opcoes) {

    return new SessaoEducativaResponse(
        sessao.getId(),
        sessao.getConteudo().getId(),
        sessao.getConteudo().getTitulo(),
        sessao.getEtapaAtual() != null
            ? EtapaEducativaResponse.fromEntity(sessao.getEtapaAtual())
            : null,
        opcoes,
        sessao.getStatus(),
        sessao.getXpConcedido(),
        sessao.getIniciadaEm(),
        sessao.getConcluidaEm());
  }
}
