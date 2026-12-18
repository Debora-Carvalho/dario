package br.com.dario.dto.auth;

import java.util.UUID;

public record LoginResponse(
    String tokenType,
    String accessToken,
    long expiresIn,
    UUID usuarioId,
    String nome,
    String email,
    boolean admin) {}
