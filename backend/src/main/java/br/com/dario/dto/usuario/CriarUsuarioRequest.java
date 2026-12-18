package br.com.dario.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Dados necessários para cadastrar um novo usuário na plataforma DARIO.")
public record CriarUsuarioRequest(
    @Schema(
            description = "Nome completo do usuário.",
            example = "Maria Silva",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 120)
        String nome,
    @Schema(
            description = "Endereço de e-mail do usuário. Deve ser único na plataforma.",
            example = "maria@email.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Email
        @Size(max = 180)
        String email,
    @Schema(
            description = "Senha de acesso do usuário. Deve possuir entre 8 e 255 caracteres.",
            example = "SenhaSegura123",
            format = "password",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(min = 8, max = 255)
        String senha,
    @Schema(
            description = "Data de nascimento do usuário, no formato AAAA-MM-DD.",
            example = "1998-05-20",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        LocalDate dataNascimento,
    @Schema(description = "Código de Endereçamento Postal do usuário.", example = "01001-000")
        @Size(max = 9)
        String cep,
    @Schema(description = "Sigla da unidade federativa do usuário.", example = "SP") @Size(max = 2)
        String estado,
    @Schema(description = "Cidade de residência do usuário.", example = "São Paulo")
        @Size(max = 120)
        String cidade,
    @Schema(description = "Gênero informado pelo usuário.", example = "Feminino") @Size(max = 30)
        String genero,
    @Schema(
            description = "Identificador do avatar selecionado pelo usuário.",
            example = "avatar_01")
        @Size(max = 50)
        String avatarId) {}
