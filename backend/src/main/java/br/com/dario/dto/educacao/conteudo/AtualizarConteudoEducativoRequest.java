package br.com.dario.dto.educacao.conteudo;

import br.com.dario.enums.TipoConteudoEducativo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarConteudoEducativoRequest(
    @NotBlank(message = "O título é obrigatório.")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
        String titulo,
    @NotBlank(message = "A descrição é obrigatória.") String descricao,
    @NotBlank(message = "A categoria é obrigatória.")
        @Size(max = 40, message = "A categoria deve ter no máximo 40 caracteres.")
        String categoria,
    @NotNull(message = "O tipo do conteúdo é obrigatório.") TipoConteudoEducativo tipo,
    @Size(max = 150, message = "A fonte deve ter no máximo 150 caracteres.") String fonte,
    String urlFonte,
    @NotNull(message = "A disponibilidade é obrigatória.") Boolean disponivel) {}
