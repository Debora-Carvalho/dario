package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@SpringJUnitConfig(OverpassServiceCacheTest.Config.class)
class OverpassServiceCacheTest {

  private static final String URL = "https://overpass.test/api/interpreter";

  private static final String RESPOSTA =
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
              "amenity": "clinic"
            }
          }
        ]
      }
      """;

  private static final String RESPOSTA_VAZIA =
      """
      {
        "elements": []
      }
      """;

  @Autowired private OverpassService overpassService;

  @Autowired private MockRestServiceServer servidor;

  @Autowired private CacheManager cacheManager;

  @Autowired private AtomicLong relogio;

  @BeforeEach
  void configurar() {
    servidor.reset();
    cacheManager.getCache("locais-mapa").clear();
    relogio.set(0);
  }

  @Test
  void deveReutilizarCacheParaMesmasCoordenadasERaio() {

    servidor
        .expect(ExpectedCount.once(), requestTo(URL))
        .andRespond(withSuccess(RESPOSTA, MediaType.APPLICATION_JSON));

    var primeiraBusca = overpassService.buscarLocais(-23.5505, -46.6333, 5);
    var segundaBusca = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertEquals(primeiraBusca, segundaBusca);
    assertEquals(1, primeiraBusca.size());

    servidor.verify();
  }

  @Test
  void deveRealizarNovaConsultaQuandoRaioForDiferente() {

    servidor
        .expect(ExpectedCount.times(2), requestTo(URL))
        .andRespond(withSuccess(RESPOSTA, MediaType.APPLICATION_JSON));

    overpassService.buscarLocais(-23.5505, -46.6333, 5);
    overpassService.buscarLocais(-23.5505, -46.6333, 10);

    servidor.verify();
  }

  @Test
  void deveRealizarNovaConsultaQuandoCoordenadasForemDiferentes() {

    servidor
        .expect(ExpectedCount.times(2), requestTo(URL))
        .andRespond(withSuccess(RESPOSTA, MediaType.APPLICATION_JSON));

    overpassService.buscarLocais(-23.5505, -46.6333, 5);
    overpassService.buscarLocais(-23.5600, -46.6400, 5);

    servidor.verify();
  }

  @Test
  void deveArmazenarResultadoVazioEmCache() {

    servidor
        .expect(ExpectedCount.once(), requestTo(URL))
        .andRespond(withSuccess(RESPOSTA_VAZIA, MediaType.APPLICATION_JSON));

    var primeiraBusca = overpassService.buscarLocais(-23.5505, -46.6333, 5);
    var segundaBusca = overpassService.buscarLocais(-23.5505, -46.6333, 5);

    assertEquals(0, primeiraBusca.size());
    assertEquals(primeiraBusca, segundaBusca);

    servidor.verify();
  }

  @Test
  void deveRealizarNovaConsultaQuandoCacheExpirar() {

    servidor
        .expect(ExpectedCount.times(2), requestTo(URL))
        .andRespond(withSuccess(RESPOSTA, MediaType.APPLICATION_JSON));

    overpassService.buscarLocais(-23.5505, -46.6333, 5);

    overpassService.buscarLocais(-23.5505, -46.6333, 5);

    relogio.addAndGet(TimeUnit.MINUTES.toNanos(31));

    overpassService.buscarLocais(-23.5505, -46.6333, 5);

    servidor.verify();
  }

  @Configuration
  @EnableCaching
  static class Config {

    @Bean
    RestClient.Builder restClientBuilder() {
      return RestClient.builder().baseUrl(URL);
    }

    @Bean
    MockRestServiceServer mockRestServiceServer(RestClient.Builder builder) {
      return MockRestServiceServer.bindTo(builder).build();
    }

    @Bean
    OverpassService overpassService(RestClient.Builder builder) {
      return new OverpassService(builder.build());
    }

    @Bean
    AtomicLong relogio() {
      return new AtomicLong();
    }

    @Bean
    Ticker ticker(AtomicLong relogio) {
      return relogio::get;
    }

    @Bean
    CacheManager cacheManager(Ticker ticker) {

      CaffeineCacheManager manager = new CaffeineCacheManager("locais-mapa");

      manager.setCaffeine(
          Caffeine.newBuilder()
              .maximumSize(500)
              .expireAfterWrite(Duration.ofMinutes(30))
              .ticker(ticker));

      return manager;
    }
  }
}
