package br.com.dario.dto.educacao.conteudo;

import br.com.dario.enums.TipoConteudoEducativo;
import br.com.dario.model.ConteudoEducativo;
import java.time.OffsetDateTime;

public record ConteudoEducativoResponse(
    Integer id,
    String titulo,
    String descricao,
    String categoria,
    TipoConteudoEducativo tipo,
    String fonte,
    String urlFonte,
    Boolean disponivel,
    OffsetDateTime criadoEm) {

  public static ConteudoEducativoResponse fromEntity(ConteudoEducativo conteudo) {
    return new ConteudoEducativoResponse(
        conteudo.getId(),
        conteudo.getTitulo(),
        conteudo.getDescricao(),
        conteudo.getCategoria(),
        conteudo.getTipo(),
        conteudo.getFonte(),
        conteudo.getUrlFonte(),
        conteudo.getDisponivel(),
        conteudo.getCriadoEm());
  }
}
