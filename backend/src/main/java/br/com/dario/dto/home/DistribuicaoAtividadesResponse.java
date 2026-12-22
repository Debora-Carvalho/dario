package br.com.dario.dto.home;

import br.com.dario.enums.CategoriaPainel;

public record DistribuicaoAtividadesResponse(CategoriaPainel categoria, long quantidade) {}
