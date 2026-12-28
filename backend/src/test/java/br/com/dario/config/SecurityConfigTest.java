package br.com.dario.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(
    controllers = SecurityConfigTest.RootController.class,
    properties = "dario.cors.allowed-origins=http://localhost:5173")
@Import({SecurityConfig.class, CorsConfig.class})
class SecurityConfigTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private JwtDecoder jwtDecoder;

  @Test
  void deveServirPaginaInicialSemAutenticacao() throws Exception {
    mockMvc.perform(get("/")).andExpect(status().isOk());
  }

  @Test
  void deveServirArquivoDaPaginaInicialSemAutenticacao() throws Exception {
    mockMvc.perform(get("/index.html")).andExpect(status().isOk());
  }

  @Test
  void deveServirLogoSemAutenticacao() throws Exception {
    mockMvc.perform(get("/logo-light.png")).andExpect(status().isOk());
  }

  @Test
  void deveManterApiProtegidaSemAutenticacao() throws Exception {
    mockMvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
  }

  @RestController
  static class RootController {

    @GetMapping("/")
    String paginaInicial() {
      return "DARIO";
    }

    @GetMapping("/index.html")
    String arquivoPaginaInicial() {
      return "DARIO";
    }

    @GetMapping("/logo-light.png")
    String logo() {
      return "logo";
    }
  }
}
