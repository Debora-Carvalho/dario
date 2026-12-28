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

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.service.AuthorizationService;
import br.com.dario.service.MissaoService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MissaoController.class)
class MissaoControllerTest {

  private static final UUID USUARIO_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MissaoService missaoService;

  @MockitoBean private AuthorizationService authorizationService;

  private MissaoResponse criarResposta() {
    return new MissaoResponse(
        1,
        "Caminhada diária",
        "Faça uma caminhada de pelo menos 20 minutos.",
        CategoriaMissao.EXERCICIO,
        15,
        true);
  }

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(USUARIO_ID.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoAdmin() {
    return jwt()
        .jwt(token -> token.subject(USUARIO_ID.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
  }

  @Test
  void deveCadastrarMissaoPessoal() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);
    when(missaoService.criar(any(CriarMissaoRequest.class), eq(USUARIO_ID), eq(false)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            post("/api/missoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 15,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"))
        .andExpect(jsonPath("$.categoria").value("EXERCICIO"))
        .andExpect(jsonPath("$.xp").value(15));

    verify(missaoService).criar(any(CriarMissaoRequest.class), eq(USUARIO_ID), eq(false));
  }

  @Test
  void deveCadastrarMissaoOficialComoAdministrador() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(true);
    when(missaoService.criar(any(CriarMissaoRequest.class), eq(USUARIO_ID), eq(true)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            post("/api/missoes")
                .with(autenticacaoAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 15,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isCreated());

    verify(missaoService).criar(any(CriarMissaoRequest.class), eq(USUARIO_ID), eq(true));
  }

  @Test
  void naoDeveCadastrarMissaoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/missoes")
                .with(autenticacaoUsuario())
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
  void naoDeveCadastrarMissaoComXpForaDaFaixaPermitida() throws Exception {
    mockMvc
        .perform(
            post("/api/missoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 21,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveListarMissoesVisiveisAoUsuario() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);
    when(missaoService.listarTodas(USUARIO_ID, false)).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(get("/api/missoes").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Caminhada diária"));

    verify(missaoService).listarTodas(USUARIO_ID, false);
  }

  @Test
  void deveListarTodasAsMissoesComoAdministrador() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(true);
    when(missaoService.listarTodas(USUARIO_ID, true)).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(get("/api/missoes").with(autenticacaoAdmin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));

    verify(missaoService).listarTodas(USUARIO_ID, true);
  }

  @Test
  void deveBuscarMissaoPorId() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);
    when(missaoService.buscarPorId(1, USUARIO_ID, false)).thenReturn(criarResposta());

    mockMvc
        .perform(get("/api/missoes/1").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"));

    verify(missaoService).buscarPorId(1, USUARIO_ID, false);
  }

  @Test
  void deveAtualizarMissao() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);
    when(missaoService.atualizar(
            eq(1), any(AtualizarMissaoRequest.class), eq(USUARIO_ID), eq(false)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            put("/api/missoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Caminhada diária",
                      "descricao": "Faça uma caminhada de pelo menos 20 minutos.",
                      "categoria": "EXERCICIO",
                      "xp": 15,
                      "disponivel": true
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Caminhada diária"));

    verify(missaoService)
        .atualizar(eq(1), any(AtualizarMissaoRequest.class), eq(USUARIO_ID), eq(false));
  }

  @Test
  void deveAtualizarMissaoParcialmente() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);
    when(missaoService.atualizarParcial(
            eq(1), any(AtualizarMissaoParcialRequest.class), eq(USUARIO_ID), eq(false)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/missoes/1")
                .with(autenticacaoUsuario())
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
            eq(1), any(AtualizarMissaoParcialRequest.class), eq(USUARIO_ID), eq(false));
  }

  @Test
  void naoDeveAtualizarParcialmenteMissaoComXpForaDaFaixaPermitida() throws Exception {
    mockMvc
        .perform(
            patch("/api/missoes/1")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "xp": 4
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveDesativarMissao() throws Exception {
    when(authorizationService.isAdmin(any(Authentication.class))).thenReturn(false);

    mockMvc
        .perform(delete("/api/missoes/1").with(autenticacaoUsuario()))
        .andExpect(status().isNoContent());

    verify(missaoService).excluir(1, USUARIO_ID, false);
  }
}
