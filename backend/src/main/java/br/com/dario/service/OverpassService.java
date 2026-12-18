package br.com.dario.service;

import br.com.dario.dto.mapa.LocalMapaResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Service
public class OverpassService {

  private final RestClient restClient;

  public OverpassService(RestClient overpassRestClient) {
    this.restClient = overpassRestClient;
  }

  @Cacheable(cacheNames = "locais-mapa", key = "#p0 + ':' + #p1 + ':' + #p2")
  public List<LocalMapaResponse> buscarLocais(double latitude, double longitude, int raioKm) {

    validarParametros(latitude, longitude, raioKm);

    String consulta = construirConsulta(latitude, longitude, raioKm);

    MultiValueMap<String, String> formulario = new LinkedMultiValueMap<>();
    formulario.add("data", consulta);

    JsonNode resposta =
        restClient
            .post()
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(formulario)
            .retrieve()
            .body(JsonNode.class);

    if (resposta == null || !resposta.has("elements")) {
      return List.of();
    }

    List<LocalMapaResponse> locais = new ArrayList<>();

    for (JsonNode elemento : resposta.path("elements")) {
      LocalMapaResponse local = converterElemento(elemento);

      if (local != null) {
        locais.add(local);
      }
    }

    return locais;
  }

  private String construirConsulta(double latitude, double longitude, int raioKm) {

    int raioMetros = raioKm * 1000;

    return """
        [out:json][timeout:25];
        (
          nwr(around:%d,%f,%f)["name"]["amenity"~"^(hospital|clinic|doctors|dentist|pharmacy|doctors_office|nursing_home|social_facility)$"];
          nwr(around:%d,%f,%f)["name"]["healthcare"];
          nwr(around:%d,%f,%f)["name"]["leisure"~"^(park|garden|sports_centre|pitch|playground|fitness_centre|recreation_ground)$"];
        );
        out center tags;
        """
        .formatted(
            raioMetros,
            latitude,
            longitude,
            raioMetros,
            latitude,
            longitude,
            raioMetros,
            latitude,
            longitude);
  }

  private LocalMapaResponse converterElemento(JsonNode elemento) {

    JsonNode tags = elemento.path("tags");

    String nome = tags.path("name").asText("");

    if (nome.isBlank()) {
      return null;
    }

    JsonNode centro = elemento.path("center");

    double lat =
        elemento.has("lat")
            ? elemento.path("lat").asDouble()
            : centro.path("lat").asDouble(Double.NaN);

    double lon =
        elemento.has("lon")
            ? elemento.path("lon").asDouble()
            : centro.path("lon").asDouble(Double.NaN);

    if (!Double.isFinite(lat) || !Double.isFinite(lon)) {
      return null;
    }

    String categoria = identificarCategoria(tags);

    if (categoria == null) {
      return null;
    }

    String tipo = identificarTipo(tags);
    String endereco = montarEndereco(tags);
    String descricao = tags.path("description").asText("");

    String id = elemento.path("type").asText() + "/" + elemento.path("id").asText();

    return new LocalMapaResponse(id, nome, categoria, tipo, lat, lon, endereco, descricao);
  }

  private String identificarCategoria(JsonNode tags) {

    String amenity = tags.path("amenity").asText("");
    String healthcare = tags.path("healthcare").asText("");
    String leisure = tags.path("leisure").asText("");

    if (!amenity.isBlank() || !healthcare.isBlank()) {
      return "health";
    }

    if (!leisure.isBlank()) {
      return "wellbeing";
    }

    return null;
  }

  private String identificarTipo(JsonNode tags) {

    for (String chave : List.of("amenity", "healthcare", "leisure")) {

      String valor = tags.path(chave).asText("");

      if (!valor.isBlank()) {
        return valor.replace("_", " ");
      }
    }

    return "Local";
  }

  private String montarEndereco(JsonNode tags) {

    List<String> partes = new ArrayList<>();

    adicionarParte(partes, tags, "addr:street");
    adicionarParte(partes, tags, "addr:housenumber");
    adicionarParte(partes, tags, "addr:suburb");
    adicionarParte(partes, tags, "addr:city");

    return partes.isEmpty() ? "Endereço não informado" : String.join(", ", partes);
  }

  private void adicionarParte(List<String> partes, JsonNode tags, String chave) {

    String valor = tags.path(chave).asText("");

    if (!valor.isBlank()) {
      partes.add(valor);
    }
  }

  private void validarParametros(double latitude, double longitude, int raioKm) {

    if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
      throw new IllegalArgumentException("Latitude inválida.");
    }

    if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
      throw new IllegalArgumentException("Longitude inválida.");
    }

    if (raioKm < 1 || raioKm > 20) {
      throw new IllegalArgumentException("O raio de busca deve estar entre 1 e 20 km.");
    }
  }
}
