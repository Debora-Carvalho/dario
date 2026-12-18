package br.com.dario.dto.exercicio;

import java.util.UUID;

public record ExercicioResponse(
    Integer id,
    UUID usuarioId,
    String nome,
    String descricao,
    String categoria,
    Integer duracaoMinutos,
    String dificuldade,
    String materiais,
    String regiaoCorporal,
    String videoUrl,
    String visibilidade,
    Boolean ativo,
    Boolean oficial) {}
