package br.com.dario.dto.missao;

import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.StatusMissao;
import br.com.dario.model.UsuarioMissao;
import java.time.LocalDate;

public record UsuarioMissaoResponse(
    Integer id,
    Integer missaoId,
    String titulo,
    String descricao,
    CategoriaMissao categoria,
    Integer xp,
    LocalDate dataAtribuicao,
    StatusMissao status) {

  public static UsuarioMissaoResponse fromEntity(UsuarioMissao usuarioMissao) {
    return new UsuarioMissaoResponse(
        usuarioMissao.getId(),
        usuarioMissao.getMissao().getId(),
        usuarioMissao.getMissao().getTitulo(),
        usuarioMissao.getMissao().getDescricao(),
        usuarioMissao.getMissao().getCategoria(),
        usuarioMissao.getMissao().getXp(),
        usuarioMissao.getDataAtribuicao(),
        usuarioMissao.getStatus());
  }
}
