package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import br.com.dario.dto.mapa.LocalMapaResponse;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

class OverpassServiceTest {

  private RestClient.Builder builder;
  private MockRestServiceServer servidor;
  private OverpassService overpassService;

  @BeforeEach
  void configurar() {
    builder = RestClient.builder().baseUrl("https://overpass.test/api/interpreter");

    servidor = MockRestServiceServer.bindTo(builder).build();

    overpassService = new OverpassService(builder.build());
  }

  @AfterEach
  void verificarRequisicoes() {
    servidor.verify();
  }

  @Test
  void deveBuscarLocaisDeSaudeEBemEstar() {
    String resposta =
        """
        {
          "elements": [
            {
              "type": "node",
              "id": 123,
              "lat": -23.5505,
              "lon": -46.6333,
              "tags": {
                "name": "Unidade de Saúde",
                "amenity": "clinic",
                "addr:street": "Rua Exemplo",
                "addr:housenumber": "100",
                "addr:city": "São Paulo"
              }
            },
            {
              "type": "way",
              "id": 456,
              "center": {
                "lat": -23.5510,
                "lon": -46.6340
              },
              "tags": {
                "name": "Parque Central",
                "leisure": "park"
              }
            }
          ]
        }
        """;

    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("around")))
        .andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));

    List<LocalMapaResponse> resultado = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertEquals(2, resultado.size());

    LocalMapaResponse unidade = resultado.get(0);

    assertEquals("node/123", unidade.id());
    assertEquals("Unidade de Saúde", unidade.nome());
    assertEquals("health", unidade.categoria());
    assertEquals("clinic", unidade.tipo());
    assertEquals(-23.5505, unidade.latitude());
    assertEquals(-46.6333, unidade.longitude());
    assertEquals("Rua Exemplo, 100, São Paulo", unidade.endereco());

    LocalMapaResponse parque = resultado.get(1);

    assertEquals("way/456", parque.id());
    assertEquals("Parque Central", parque.nome());
    assertEquals("wellbeing", parque.categoria());
    assertEquals("park", parque.tipo());
    assertEquals(-23.5510, parque.latitude());
    assertEquals(-46.6340, parque.longitude());
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoExistiremElementos() {
    String resposta =
        """
        {
          "elements": []
        }
        """;

    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));

    List<LocalMapaResponse> resultado = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());
  }

  @Test
  void deveIgnorarLocalSemNome() {
    String resposta =
        """
        {
          "elements": [
            {
              "type": "node",
              "id": 123,
              "lat": -23.5505,
              "lon": -46.6333,
              "tags": {
                "amenity": "clinic"
              }
            }
          ]
        }
        """;

    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));

    List<LocalMapaResponse> resultado = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertTrue(resultado.isEmpty());
  }

  @Test
  void deveIgnorarElementoSemCoordenadasValidas() {
    String resposta =
        """
        {
          "elements": [
            {
              "type": "node",
              "id": 123,
              "tags": {
                "name": "Clínica Exemplo",
                "amenity": "clinic"
              }
            }
          ]
        }
        """;

    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));

    List<LocalMapaResponse> resultado = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertTrue(resultado.isEmpty());
  }

  @Test
  void deveRetornarEnderecoPadraoQuandoNaoExistirEndereco() {
    String resposta =
        """
        {
          "elements": [
            {
              "type": "node",
              "id": 123,
              "lat": -23.5505,
              "lon": -46.6333,
              "tags": {
                "name": "Parque Central",
                "leisure": "park"
              }
            }
          ]
        }
        """;

    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));

    List<LocalMapaResponse> resultado = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertEquals(1, resultado.size());
    assertEquals("Endereço não informado", resultado.get(0).endereco());
  }

  @Test
  void deveLancarExcecaoParaLatitudeInvalida() {
    assertThrows(
        IllegalArgumentException.class, () -> overpassService.buscarLocais(91, -46.6333, 5));
  }

  @Test
  void deveLancarExcecaoParaLongitudeInvalida() {
    assertThrows(
        IllegalArgumentException.class, () -> overpassService.buscarLocais(-23.5505, 181, 5));
  }

  @Test
  void deveLancarExcecaoParaRaioMenorQueUm() {
    assertThrows(
        IllegalArgumentException.class, () -> overpassService.buscarLocais(-23.5505, -46.6333, 0));
  }

  @Test
  void deveLancarExcecaoParaRaioMaiorQueVinte() {
    assertThrows(
        IllegalArgumentException.class, () -> overpassService.buscarLocais(-23.5505, -46.6333, 21));
  }

  @Test
  void deveRejeitarCoordenadasNaoFinitas() {
    assertThrows(
        IllegalArgumentException.class,
        () -> overpassService.buscarLocais(Double.NaN, -46.6333, 5));

    assertThrows(
        IllegalArgumentException.class,
        () -> overpassService.buscarLocais(-23.5505, Double.POSITIVE_INFINITY, 5));
  }

  @Test
  void devePropagarErroQuandoOverpassRetornarErroHttp() {
    servidor
        .expect(requestTo("https://overpass.test/api/interpreter"))
        .andRespond(withServerError());

    assertThrows(
        HttpServerErrorException.class, () -> overpassService.buscarLocais(-23.5505, -46.6333, 5));
  }
}
