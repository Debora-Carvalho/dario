package br.com.dario.dto.usuario;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import java.time.LocalDate;

@Schema(
    name = "AtualizarUsuarioParcialRequest",
    description =
        "Dados para atualização parcial de um usuário. "
            + "Somente os campos enviados serão modificados.")
public class AtualizarUsuarioParcialRequest {

  @Schema(description = "Nome do usuário.", example = "Maria Silva")
  private String nome;

  private boolean nomeEnviado;

  @Schema(description = "E-mail do usuário.", example = "maria@email.com")
  private String email;

  private boolean emailEnviado;

  @Schema(description = "Data de nascimento.", example = "1998-05-20")
  private LocalDate dataNascimento;

  private boolean dataNascimentoEnviada;

  @Schema(
      description = "CEP do usuário. Envie null para remover o valor.",
      example = "01001-000",
      nullable = true)
  private String cep;

  private boolean cepEnviado;

  @Schema(
      description = "Estado do usuário. Envie null para remover o valor.",
      example = "SP",
      nullable = true)
  private String estado;

  private boolean estadoEnviado;

  @Schema(
      description = "Cidade do usuário. Envie null para remover o valor.",
      example = "São Paulo",
      nullable = true)
  private String cidade;

  private boolean cidadeEnviada;

  @Schema(
      description = "Gênero informado pelo usuário. Envie null para remover o valor.",
      example = "Feminino",
      nullable = true)
  private String genero;

  private boolean generoEnviado;

  @Schema(
      description = "Identificador do avatar. Envie null para remover o valor.",
      example = "avatar-01",
      nullable = true)
  private String avatarId;

  private boolean avatarIdEnviado;

  @Schema(
      description = "Latitude aproximada do endereço. Envie null para remover o valor.",
      example = "-23.5505",
      nullable = true)
  private Double latitude;

  private boolean latitudeEnviada;

  @Schema(
      description = "Longitude aproximada do endereço. Envie null para remover o valor.",
      example = "-46.6333",
      nullable = true)
  private Double longitude;

  private boolean longitudeEnviada;

  @JsonProperty("nome")
  public void setNome(String nome) {
    this.nome = nome;
    this.nomeEnviado = true;
  }

  @JsonProperty("email")
  public void setEmail(String email) {
    this.email = email;
    this.emailEnviado = true;
  }

  @JsonProperty("dataNascimento")
  public void setDataNascimento(LocalDate dataNascimento) {
    this.dataNascimento = dataNascimento;
    this.dataNascimentoEnviada = true;
  }

  @JsonProperty("cep")
  public void setCep(String cep) {
    this.cep = cep;
    this.cepEnviado = true;
  }

  @JsonProperty("estado")
  public void setEstado(String estado) {
    this.estado = estado;
    this.estadoEnviado = true;
  }

  @JsonProperty("cidade")
  public void setCidade(String cidade) {
    this.cidade = cidade;
    this.cidadeEnviada = true;
  }

  @JsonProperty("genero")
  public void setGenero(String genero) {
    this.genero = genero;
    this.generoEnviado = true;
  }

  @JsonProperty("avatarId")
  public void setAvatarId(String avatarId) {
    this.avatarId = avatarId;
    this.avatarIdEnviado = true;
  }

  @JsonProperty("latitude")
  public void setLatitude(Double latitude) {
    this.latitude = latitude;
    this.latitudeEnviada = true;
  }

  @JsonProperty("longitude")
  public void setLongitude(Double longitude) {
    this.longitude = longitude;
    this.longitudeEnviada = true;
  }

  public String getNome() {
    return nome;
  }

  public boolean isNomeEnviado() {
    return nomeEnviado;
  }

  public String getEmail() {
    return email;
  }

  public boolean isEmailEnviado() {
    return emailEnviado;
  }

  public LocalDate getDataNascimento() {
    return dataNascimento;
  }

  public boolean isDataNascimentoEnviada() {
    return dataNascimentoEnviada;
  }

  public String getCep() {
    return cep;
  }

  public boolean isCepEnviado() {
    return cepEnviado;
  }

  public String getEstado() {
    return estado;
  }

  public boolean isEstadoEnviado() {
    return estadoEnviado;
  }

  public String getCidade() {
    return cidade;
  }

  public boolean isCidadeEnviada() {
    return cidadeEnviada;
  }

  public String getGenero() {
    return genero;
  }

  public boolean isGeneroEnviado() {
    return generoEnviado;
  }

  public String getAvatarId() {
    return avatarId;
  }

  public boolean isAvatarIdEnviado() {
    return avatarIdEnviado;
  }

  public Double getLatitude() {
    return latitude;
  }

  public boolean isLatitudeEnviada() {
    return latitudeEnviada;
  }

  public Double getLongitude() {
    return longitude;
  }

  public boolean isLongitudeEnviada() {
    return longitudeEnviada;
  }

  @AssertTrue(message = "O nome deve ser informado e não pode estar vazio.")
  public boolean isNomeValido() {
    return !nomeEnviado || (nome != null && !nome.isBlank() && nome.length() <= 120);
  }

  @AssertTrue(message = "O e-mail informado é inválido.")
  public boolean isEmailValido() {
    if (!emailEnviado) {
      return true;
    }

    return email != null
        && email.length() <= 180
        && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
  }

  @AssertTrue(message = "A data de nascimento não pode ser nula.")
  public boolean isDataNascimentoValida() {
    return !dataNascimentoEnviada || dataNascimento != null;
  }

  @AssertTrue(message = "O CEP deve possuir no máximo 9 caracteres.")
  public boolean isCepValido() {
    return cep == null || cep.length() <= 9;
  }

  @AssertTrue(message = "O estado deve possuir no máximo 2 caracteres.")
  public boolean isEstadoValido() {
    return estado == null || estado.length() <= 2;
  }

  @AssertTrue(message = "A cidade deve possuir no máximo 120 caracteres.")
  public boolean isCidadeValida() {
    return cidade == null || cidade.length() <= 120;
  }

  @AssertTrue(message = "O gênero deve possuir no máximo 30 caracteres.")
  public boolean isGeneroValido() {
    return genero == null || genero.length() <= 30;
  }

  @AssertTrue(message = "O identificador do avatar deve possuir no máximo 50 caracteres.")
  public boolean isAvatarIdValido() {
    return avatarId == null || avatarId.length() <= 50;
  }

  @AssertTrue(message = "A latitude deve estar entre -90 e 90.")
  public boolean isLatitudeValida() {
    return latitude == null || (latitude >= -90 && latitude <= 90);
  }

  @AssertTrue(message = "A longitude deve estar entre -180 e 180.")
  public boolean isLongitudeValida() {
    return longitude == null || (longitude >= -180 && longitude <= 180);
  }
}
