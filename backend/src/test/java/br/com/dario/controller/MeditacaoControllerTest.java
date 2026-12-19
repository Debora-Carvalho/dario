package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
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

import br.com.dario.dto.meditacao.AtualizarMeditacaoParcialRequest;
import br.com.dario.dto.meditacao.AtualizarMeditacaoRequest;
import br.com.dario.dto.meditacao.CriarMeditacaoRequest;
import br.com.dario.dto.meditacao.MeditacaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.service.MeditacaoService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MeditacaoController.class)
class MeditacaoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MeditacaoService meditacaoService;

  private MeditacaoResponse response;
  private UUID usuarioId;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    response =
        new MeditacaoResponse(
            1,
            "Respire e relaxe",
            "Uma prática para aliviar a tensão.",
            3,
            "Respire profundamente.",
            true);
  }

  private JwtRequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  @Test
  void deveCriarMeditacaoComSucesso() throws Exception {
    when(meditacaoService.criar(any(CriarMeditacaoRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/meditacoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Respire e relaxe",
                      "descricao": "Uma prática para aliviar a tensão.",
                      "duracaoMinutos": 3,
                      "instrucao": "Respire profundamente.",
                      "ativa": true
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Respire e relaxe"))
        .andExpect(jsonPath("$.duracaoMinutos").value(3))
        .andExpect(jsonPath("$.ativa").value(true));

    verify(meditacaoService).criar(any(CriarMeditacaoRequest.class));
  }

  @Test
  void naoDeveCriarMeditacaoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/meditacoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "",
                      "descricao": "",
                      "duracaoMinutos": 0,
                      "instrucao": ""
                    }
                    """))
        .andExpect(status().isBadRequest());

    verify(meditacaoService, never()).criar(any(CriarMeditacaoRequest.class));
  }

  @Test
  void deveListarTodasAsMeditacoes() throws Exception {
    when(meditacaoService.listarTodas()).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/meditacoes").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Respire e relaxe"));

    verify(meditacaoService).listarTodas();
  }

  @Test
  void deveListarSomenteMeditacoesAtivas() throws Exception {
    when(meditacaoService.listarAtivas()).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/meditacoes/ativas").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].ativa").value(true));

    verify(meditacaoService).listarAtivas();
  }

  @Test
  void deveBuscarMeditacaoPorId() throws Exception {
    when(meditacaoService.buscarPorId(1)).thenReturn(response);

    mockMvc
        .perform(get("/api/meditacoes/1").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Respire e relaxe"));

    verify(meditacaoService).buscarPorId(1);
  }

  @Test
  void deveRetornar404AoBuscarMeditacaoInexistente() throws Exception {
    when(meditacaoService.buscarPorId(99))
        .thenThrow(new RecursoNaoEncontradoException("Meditação não encontrada."));

    mockMvc
        .perform(get("/api/meditacoes/99").with(autenticacaoUsuario()))
        .andExpect(status().isNotFound());
  }

  @Test
  void deveAtualizarMeditacaoComSucesso() throws Exception {
    when(meditacaoService.atualizar(eq(1), any(AtualizarMeditacaoRequest.class)))
        .thenReturn(response);

    mockMvc
        .perform(
            put("/api/meditacoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Respire e relaxe",
                      "descricao": "Uma prática para aliviar a tensão.",
                      "duracaoMinutos": 3,
                      "instrucao": "Respire profundamente.",
                      "ativa": true
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Respire e relaxe"));

    verify(meditacaoService).atualizar(eq(1), any(AtualizarMeditacaoRequest.class));
  }

  @Test
  void naoDeveAtualizarMeditacaoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            put("/api/meditacoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "",
                      "descricao": "",
                      "duracaoMinutos": -1,
                      "instrucao": "",
                      "ativa": null
                    }
                    """))
        .andExpect(status().isBadRequest());

    verify(meditacaoService, never()).atualizar(eq(1), any(AtualizarMeditacaoRequest.class));
  }

  @Test
  void deveAtualizarMeditacaoParcialmente() throws Exception {
    when(meditacaoService.atualizarParcial(eq(1), any(AtualizarMeditacaoParcialRequest.class)))
        .thenReturn(response);

    mockMvc
        .perform(
            patch("/api/meditacoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "duracaoMinutos": 6
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.titulo").value("Respire e relaxe"));

    verify(meditacaoService).atualizarParcial(eq(1), any(AtualizarMeditacaoParcialRequest.class));
  }

  @Test
  void naoDeveAtualizarParcialmenteSemInformarCampos() throws Exception {
    mockMvc
        .perform(
            patch("/api/meditacoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());

    verify(meditacaoService, never())
        .atualizarParcial(eq(1), any(AtualizarMeditacaoParcialRequest.class));
  }

  @Test
  void deveDesativarMeditacaoComSucesso() throws Exception {
    doNothing().when(meditacaoService).excluir(1);

    mockMvc
        .perform(delete("/api/meditacoes/1").with(autenticacaoUsuario()))
        .andExpect(status().isNoContent());

    verify(meditacaoService).excluir(1);
  }

  @Test
  void deveRetornar404AoDesativarMeditacaoInexistente() throws Exception {
    doThrow(new RecursoNaoEncontradoException("Meditação não encontrada."))
        .when(meditacaoService)
        .excluir(99);

    mockMvc
        .perform(delete("/api/meditacoes/99").with(autenticacaoUsuario()))
        .andExpect(status().isNotFound());

    verify(meditacaoService).excluir(99);
  }
}
