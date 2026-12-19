package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.usuarioMeditacao.UsuarioMeditacaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.service.UsuarioMeditacaoService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UsuarioMeditacaoController.class)
class UsuarioMeditacaoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private UsuarioMeditacaoService usuarioMeditacaoService;

  private final UUID usuarioId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

  private UsuarioMeditacaoResponse response;

  @BeforeEach
  void setUp() {
    response =
        new UsuarioMeditacaoResponse(1, 2, "Comece bem o dia", 5, LocalDate.of(2026, 12, 18));
  }

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  @Test
  void deveRegistrarMeditacaoComSucesso() throws Exception {
    when(usuarioMeditacaoService.registrar(usuarioId, 2)).thenReturn(response);

    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/meditacoes", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "meditacaoId": 2
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.meditacaoId").value(2))
        .andExpect(jsonPath("$.titulo").value("Comece bem o dia"))
        .andExpect(jsonPath("$.duracaoMinutos").value(5))
        .andExpect(jsonPath("$.dataRealizacao").value("2026-12-18"));

    verify(usuarioMeditacaoService).registrar(usuarioId, 2);
  }

  @Test
  void naoDeveRegistrarMeditacaoComIdInvalido() throws Exception {
    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/meditacoes", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "meditacaoId": 0
                    }
                    """))
        .andExpect(status().isBadRequest());

    verify(usuarioMeditacaoService, never()).registrar(any(UUID.class), any());
  }

  @Test
  void naoDeveRegistrarMeditacaoSemInformarId() throws Exception {
    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/meditacoes", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());

    verify(usuarioMeditacaoService, never()).registrar(any(UUID.class), any());
  }

  @Test
  void deveRetornar404AoRegistrarMeditacaoParaUsuarioInexistente() throws Exception {
    when(usuarioMeditacaoService.registrar(usuarioId, 2))
        .thenThrow(new RecursoNaoEncontradoException("Usuário não encontrado."));

    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/meditacoes", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "meditacaoId": 2
                    }
                    """))
        .andExpect(status().isNotFound());

    verify(usuarioMeditacaoService).registrar(usuarioId, 2);
  }

  @Test
  void deveListarHistoricoDeMeditacoes() throws Exception {
    when(usuarioMeditacaoService.listarHistorico(usuarioId)).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/meditacoes", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].meditacaoId").value(2))
        .andExpect(jsonPath("$[0].titulo").value("Comece bem o dia"));

    verify(usuarioMeditacaoService).listarHistorico(usuarioId);
  }

  @Test
  void deveRetornarHistoricoVazioQuandoUsuarioNaoPossuirRealizacoes() throws Exception {
    when(usuarioMeditacaoService.listarHistorico(usuarioId)).thenReturn(List.of());

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/meditacoes", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(usuarioMeditacaoService).listarHistorico(usuarioId);
  }

  @Test
  void deveRetornar404AoConsultarHistoricoDeUsuarioInexistente() throws Exception {
    when(usuarioMeditacaoService.listarHistorico(usuarioId))
        .thenThrow(new RecursoNaoEncontradoException("Usuário não encontrado."));

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/meditacoes", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isNotFound());
  }

  @Test
  void deveListarMeditacoesPorData() throws Exception {
    LocalDate data = LocalDate.of(2026, 12, 18);

    when(usuarioMeditacaoService.listarPorData(usuarioId, data)).thenReturn(List.of(response));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/data/2026-12-18", usuarioId)
                .with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].dataRealizacao").value("2026-12-18"));

    verify(usuarioMeditacaoService).listarPorData(usuarioId, data);
  }

  @Test
  void naoDeveConsultarMeditacoesComDataInvalida() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/data/data-invalida", usuarioId)
                .with(autenticacaoUsuario()))
        .andExpect(status().isBadRequest());

    verify(usuarioMeditacaoService, never()).listarPorData(eq(usuarioId), any());
  }

  @Test
  void deveListarMeditacoesPorPeriodo() throws Exception {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 31);

    when(usuarioMeditacaoService.listarPorPeriodo(usuarioId, inicio, fim))
        .thenReturn(List.of(response));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/periodo", usuarioId)
                .with(autenticacaoUsuario())
                .param("inicio", "2026-12-01")
                .param("fim", "2026-12-31"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Comece bem o dia"));

    verify(usuarioMeditacaoService).listarPorPeriodo(usuarioId, inicio, fim);
  }

  @Test
  void naoDeveConsultarMeditacoesComPeriodoInvalido() throws Exception {
    LocalDate inicio = LocalDate.of(2026, 12, 31);
    LocalDate fim = LocalDate.of(2026, 12, 1);

    when(usuarioMeditacaoService.listarPorPeriodo(usuarioId, inicio, fim))
        .thenThrow(new IllegalArgumentException("O período informado é inválido."));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/periodo", usuarioId)
                .with(autenticacaoUsuario())
                .param("inicio", "2026-12-31")
                .param("fim", "2026-12-01"))
        .andExpect(status().isBadRequest());

    verify(usuarioMeditacaoService).listarPorPeriodo(usuarioId, inicio, fim);
  }

  @Test
  void naoDeveConsultarPeriodoSemInformarDatas() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/periodo", usuarioId)
                .with(autenticacaoUsuario())
                .param("inicio", "2026-12-01"))
        .andExpect(status().isBadRequest());

    verify(usuarioMeditacaoService, never()).listarPorPeriodo(any(), any(), any());
  }

  @Test
  void deveContarRealizacoesDeMeditacao() throws Exception {
    when(usuarioMeditacaoService.contarRealizacoes(usuarioId)).thenReturn(25L);

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/total", usuarioId)
                .with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(25));

    verify(usuarioMeditacaoService).contarRealizacoes(usuarioId);
  }

  @Test
  void deveRetornar404AoContarRealizacoesDeUsuarioInexistente() throws Exception {
    when(usuarioMeditacaoService.contarRealizacoes(usuarioId))
        .thenThrow(new RecursoNaoEncontradoException("Usuário não encontrado."));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/meditacoes/total", usuarioId)
                .with(autenticacaoUsuario()))
        .andExpect(status().isNotFound());

    verify(usuarioMeditacaoService).contarRealizacoes(usuarioId);
  }
}
