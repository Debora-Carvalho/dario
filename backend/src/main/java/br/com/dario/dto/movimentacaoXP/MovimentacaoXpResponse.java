package br.com.dario.dto.movimentacaoXP;

import br.com.dario.enums.OrigemXp;
import br.com.dario.model.MovimentacaoXp;
import java.time.OffsetDateTime;

public record MovimentacaoXpResponse(
    Integer id,
    OrigemXp origem,
    Integer referenciaId,
    Integer xp,
    boolean ativo,
    OffsetDateTime dataRegistro) {

  public static MovimentacaoXpResponse fromEntity(MovimentacaoXp movimentacao) {
    return new MovimentacaoXpResponse(
        movimentacao.getId(),
        movimentacao.getOrigem(),
        movimentacao.getReferenciaId(),
        movimentacao.getXp(),
        movimentacao.isAtivo(),
        movimentacao.getDataRegistro());
  }
}
