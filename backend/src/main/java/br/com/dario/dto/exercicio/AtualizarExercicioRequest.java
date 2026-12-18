package br.com.dario.dto.exercicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AtualizarExercicioRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotBlank String descricao,
    @NotBlank @Size(max = 40) String categoria,
    @NotNull @Positive Integer duracaoMinutos,
    @NotBlank @Pattern(regexp = "INICIANTE|INTERMEDIARIO|AVANCADO") String dificuldade,
    String materiais,
    @NotBlank @Size(max = 80) String regiaoCorporal,
    @Size(max = 500) String videoUrl,
    @NotBlank @Pattern(regexp = "PUBLICO|PRIVADO") String visibilidade) {}
