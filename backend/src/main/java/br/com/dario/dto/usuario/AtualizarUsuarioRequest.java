package br.com.dario.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Dados cadastrais utilizados para atualizar um usuário existente.")
public record AtualizarUsuarioRequest(
    @Schema(
            description = "Nome completo atualizado do usuário.",
            example = "Maria Silva Santos",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 120)
        String nome,
    @Schema(
            description = "Endereço de e-mail atualizado. Deve ser único na plataforma.",
            example = "maria.santos@email.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Email
        @Size(max = 180)
        String email,
    @Schema(
            description = "Data de nascimento do usuário, no formato AAAA-MM-DD.",
            example = "1998-05-20",
            requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        LocalDate dataNascimento,
    @Schema(description = "Código de Endereçamento Postal atualizado.", example = "01001-000")
        @Size(max = 9)
        String cep,
    @Schema(description = "Sigla da unidade federativa do usuário.", example = "SP") @Size(max = 2)
        String estado,
    @Schema(description = "Cidade de residência do usuário.", example = "São Paulo")
        @Size(max = 120)
        String cidade,
    @Schema(description = "Latitude aproximada do endereço atualizado.", example = "-23.5505")
        Double latitude,
    @Schema(description = "Longitude aproximada do endereço atualizado.", example = "-46.6333")
        Double longitude,
    @Schema(description = "Gênero informado pelo usuário.", example = "Feminino") @Size(max = 30)
        String genero,
    @Schema(
            description = "Identificador do avatar selecionado pelo usuário.",
            example = "avatar_02")
        @Size(max = 50)
        String avatarId) {

  @AssertTrue(message = "A latitude deve estar entre -90 e 90.")
  public boolean isLatitudeValida() {
    return latitude == null || (Double.isFinite(latitude) && latitude >= -90 && latitude <= 90);
  }

  @AssertTrue(message = "A longitude deve estar entre -180 e 180.")
  public boolean isLongitudeValida() {
    return longitude == null
        || (Double.isFinite(longitude) && longitude >= -180 && longitude <= 180);
  }
}
