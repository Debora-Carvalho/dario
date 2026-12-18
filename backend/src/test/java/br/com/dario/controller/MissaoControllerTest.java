package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.service.MissaoService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MissaoController.class)
class MissaoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MissaoService missaoService;

  private MissaoResponse criarResposta() {
    return new MissaoResponse(
        1,
        "Caminhada diária",
        "Faça uma caminhada de pelo menos 20 minutos.",
        CategoriaMissao.EXERCICIO,
        50,
        true);
  }

  @Test
  void deveCadastrarMissao() throws Exception {
    when(missaoService.criar(any(CriarMissaoRequest.class))).thenReturn(criarResposta());

    mockMvc
        .perform(
            post("/api/missoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 50,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"))
        .andExpect(jsonPath("$.categoria").value("EXERCICIO"))
        .andExpect(jsonPath("$.xp").value(50));

    verify(missaoService).criar(any(CriarMissaoRequest.class));
  }

  @Test
  void naoDeveCadastrarMissaoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/missoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "",
                      "descricao": "",
                      "categoria": null,
                      "xp": 0,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveListarTodasAsMissoes() throws Exception {
    when(missaoService.listarTodas()).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(get("/api/missoes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Caminhada diária"));

    verify(missaoService).listarTodas();
  }

  @Test
  void deveBuscarMissaoPorId() throws Exception {
    when(missaoService.buscarPorId(1)).thenReturn(criarResposta());

    mockMvc
        .perform(get("/api/missoes/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"));

    verify(missaoService).buscarPorId(1);
  }

  @Test
  void deveAtualizarMissao() throws Exception {
    when(missaoService.atualizar(
            org.mockito.ArgumentMatchers.eq(1), any(AtualizarMissaoRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            put("/api/missoes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 50,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"));

    verify(missaoService)
        .atualizar(org.mockito.ArgumentMatchers.eq(1), any(AtualizarMissaoRequest.class));
  }

  @Test
  void deveAtualizarMissaoParcialmente() throws Exception {
    when(missaoService.atualizarParcial(
            org.mockito.ArgumentMatchers.eq(1), any(AtualizarMissaoParcialRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/missoes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada de 30 minutos"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"));

    verify(missaoService)
        .atualizarParcial(
            org.mockito.ArgumentMatchers.eq(1), any(AtualizarMissaoParcialRequest.class));
  }

  @Test
  void deveDesativarMissao() throws Exception {
    mockMvc.perform(delete("/api/missoes/1")).andExpect(status().isNoContent());

    verify(missaoService).excluir(1);
  }
}
