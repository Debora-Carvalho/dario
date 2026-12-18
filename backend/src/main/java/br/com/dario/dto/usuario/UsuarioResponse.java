package br.com.dario.dto.usuario;

import java.time.LocalDate;
import java.util.UUID;

public record UsuarioResponse(
    UUID id,
    String nome,
    String email,
    LocalDate dataNascimento,
    String cep,
    String estado,
    String cidade,
    Double latitude,
    Double longitude,
    String genero,
    String avatarId,
    boolean isAdmin,
    LocalDate criadoEm) {}
