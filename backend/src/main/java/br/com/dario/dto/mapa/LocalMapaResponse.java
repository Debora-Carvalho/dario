package br.com.dario.dto.mapa;

public record LocalMapaResponse(
    String id,
    String nome,
    String categoria,
    String tipo,
    double latitude,
    double longitude,
    String endereco,
    String descricao) {}
