package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.campanha.AtualizarCampanhaParcialRequest;
import br.com.dario.dto.campanha.AtualizarCampanhaRequest;
import br.com.dario.dto.campanha.CampanhaResponse;
import br.com.dario.dto.campanha.CriarCampanhaRequest;
import br.com.dario.service.CampanhaService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CampanhaController.class)
class CampanhaControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private CampanhaService campanhaService;

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoAdmin() {
    return jwt()
        .jwt(token -> token.subject("123e4567-e89b-12d3-a456-426614174000"))
        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
  }

  private CampanhaResponse criarResposta() {
    return new CampanhaResponse(
        1,
        "Janeiro Branco",
        "Campanha de conscientização sobre saúde mental.",
        "Saúde mental",
        true,
        1,
        1,
        1,
        31,
        null,
        null,
        "#A78BC2",
        true);
  }

  @Test
  void deveCadastrarCampanha() throws Exception {
    when(campanhaService.criar(any(CriarCampanhaRequest.class))).thenReturn(criarResposta());

    mockMvc
        .perform(
            post("/api/campanhas")
                .with(autenticacaoAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Janeiro Branco",
                      "descricao": "Campanha de conscientização sobre saúde mental.",
                      "categoria": "Saúde mental",
                      "recorrente": true,
                      "mesInicio": 1,
                      "diaInicio": 1,
                      "mesFim": 1,
                      "diaFim": 31,
                      "corFaixa": "#A78BC2"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Janeiro Branco"))
        .andExpect(jsonPath("$.categoria").value("Saúde mental"))
        .andExpect(jsonPath("$.recorrente").value(true))
        .andExpect(jsonPath("$.corFaixa").value("#A78BC2"));

    verify(campanhaService).criar(any(CriarCampanhaRequest.class));
  }

  @Test
  void naoDeveCadastrarCampanhaComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/campanhas")
                .with(autenticacaoAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "",
                      "descricao": "",
                      "categoria": "",
                      "recorrente": null,
                      "corFaixa": "cor-invalida"
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveListarCampanhasAtivas() throws Exception {
    when(campanhaService.listarAtivas()).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(get("/api/campanhas").with(autenticacaoAdmin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Janeiro Branco"));

    verify(campanhaService).listarAtivas();
  }

  @Test
  void deveListarCampanhasPorCategoria() throws Exception {
    when(campanhaService.listarPorCategoria("Saúde mental")).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get("/api/campanhas/categoria/{categoria}", "Saúde mental").with(autenticacaoAdmin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].categoria").value("Saúde mental"));

    verify(campanhaService).listarPorCategoria("Saúde mental");
  }

  @Test
  void deveListarCampanhasPorPeriodo() throws Exception {
    LocalDate inicio = LocalDate.of(2027, 1, 1);
    LocalDate fim = LocalDate.of(2027, 1, 31);

    when(campanhaService.listarPorPeriodo(inicio, fim)).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get("/api/campanhas/periodo")
                .with(autenticacaoAdmin())
                .param("inicio", "2027-01-01")
                .param("fim", "2027-01-31"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Janeiro Branco"));

    verify(campanhaService).listarPorPeriodo(inicio, fim);
  }

  @Test
  void deveBuscarCampanhaPorId() throws Exception {
    when(campanhaService.buscarPorId(1)).thenReturn(criarResposta());

    mockMvc
        .perform(get("/api/campanhas/1").with(autenticacaoAdmin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Janeiro Branco"));

    verify(campanhaService).buscarPorId(1);
  }

  @Test
  void deveAtualizarCampanha() throws Exception {
    when(campanhaService.atualizar(eq(1), any(AtualizarCampanhaRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            put("/api/campanhas/1")
                .with(autenticacaoAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Janeiro Branco",
                      "descricao": "Campanha de conscientização sobre saúde mental.",
                      "categoria": "Saúde mental",
                      "recorrente": true,
                      "mesInicio": 1,
                      "diaInicio": 1,
                      "mesFim": 1,
                      "diaFim": 31,
                      "corFaixa": "#A78BC2"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Janeiro Branco"));

    verify(campanhaService).atualizar(eq(1), any(AtualizarCampanhaRequest.class));
  }

  @Test
  void deveAtualizarCampanhaParcialmente() throws Exception {
    when(campanhaService.atualizarParcialmente(eq(1), any(AtualizarCampanhaParcialRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/campanhas/1")
                .with(autenticacaoAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Janeiro Branco atualizado"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));

    verify(campanhaService)
        .atualizarParcialmente(eq(1), any(AtualizarCampanhaParcialRequest.class));
  }

  @Test
  void deveDesativarCampanha() throws Exception {
    mockMvc
        .perform(delete("/api/campanhas/1").with(autenticacaoAdmin()))
        .andExpect(status().isNoContent());

    verify(campanhaService).excluir(1);
  }
}
