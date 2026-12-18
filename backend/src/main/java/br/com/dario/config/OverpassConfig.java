package br.com.dario.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OverpassConfig {

  @Bean
  public RestClient.Builder restClientBuilder() {
    return RestClient.builder();
  }

  @Bean
  public RestClient overpassRestClient(
      RestClient.Builder builder, @Value("${dario.mapa.overpass.url}") String url) {

    return builder.baseUrl(url).build();
  }
}
