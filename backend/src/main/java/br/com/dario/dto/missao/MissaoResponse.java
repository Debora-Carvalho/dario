package br.com.dario.dto.missao;

import br.com.dario.enums.CategoriaMissao;
import br.com.dario.model.Missao;

public record MissaoResponse(
    Integer id,
    String titulo,
    String descricao,
    CategoriaMissao categoria,
    Integer xp,
    Boolean disponivel) {

  public static MissaoResponse fromEntity(Missao missao) {
    return new MissaoResponse(
        missao.getId(),
        missao.getTitulo(),
        missao.getDescricao(),
        missao.getCategoria(),
        missao.getXp(),
        missao.getDisponivel());
  }
}
