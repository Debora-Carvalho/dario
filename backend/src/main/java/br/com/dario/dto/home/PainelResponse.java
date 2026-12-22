package br.com.dario.dto.home;

import java.util.List;

public record PainelResponse(
    ResumoHomeResponse indicadores,
    List<EvolucaoAtividadesResponse> evolucaoAtividades,
    List<DistribuicaoAtividadesResponse> distribuicaoAtividades) {}
