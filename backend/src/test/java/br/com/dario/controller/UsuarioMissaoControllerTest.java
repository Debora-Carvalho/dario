package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.missao.AtualizarStatusMissaoRequest;
import br.com.dario.dto.missao.UsuarioMissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.StatusMissao;
import br.com.dario.service.UsuarioMissaoService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(UsuarioMissaoController.class)
class UsuarioMissaoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private UsuarioMissaoService usuarioMissaoService;

  private final UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

  private RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  private UsuarioMissaoResponse criarResposta() {
    return new UsuarioMissaoResponse(
        1,
        10,
        "Caminhada diária",
        "Faça uma caminhada de pelo menos 20 minutos.",
        CategoriaMissao.EXERCICIO,
        50,
        LocalDate.now(),
        StatusMissao.PENDENTE);
  }

  @Test
  void deveConsultarMissoesDoDia() throws Exception {
    when(usuarioMissaoService.buscarMissoesDoDia(usuarioId)).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/missoes/hoje", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Caminhada diária"))
        .andExpect(jsonPath("$[0].categoria").value("EXERCICIO"))
        .andExpect(jsonPath("$[0].status").value("PENDENTE"));

    verify(usuarioMissaoService).buscarMissoesDoDia(usuarioId);
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoHouverMissoes() throws Exception {
    when(usuarioMissaoService.buscarMissoesDoDia(usuarioId)).thenReturn(List.of());

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/missoes/hoje", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(usuarioMissaoService).buscarMissoesDoDia(usuarioId);
  }

  @Test
  void deveAtualizarStatusDaMissao() throws Exception {
    UsuarioMissaoResponse resposta = criarResposta();

    UsuarioMissaoResponse respostaAtualizada =
        new UsuarioMissaoResponse(
            resposta.id(),
            resposta.missaoId(),
            resposta.titulo(),
            resposta.descricao(),
            resposta.categoria(),
            resposta.xp(),
            resposta.dataAtribuicao(),
            StatusMissao.CONCLUIDA);

    when(usuarioMissaoService.atualizarStatus(
            eq(usuarioId), eq(1), any(AtualizarStatusMissaoRequest.class)))
        .thenReturn(respostaAtualizada);

    mockMvc
        .perform(
            patch("/api/usuarios/{usuarioId}/missoes/{atribuicaoId}/status", usuarioId, 1)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "status": "CONCLUIDA"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.status").value("CONCLUIDA"));

    verify(usuarioMissaoService)
        .atualizarStatus(eq(usuarioId), eq(1), any(AtualizarStatusMissaoRequest.class));
  }

  @Test
  void naoDeveAtualizarStatusQuandoForNulo() throws Exception {
    mockMvc
        .perform(
            patch("/api/usuarios/{usuarioId}/missoes/{atribuicaoId}/status", usuarioId, 1)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "status": null
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void naoDeveAtualizarStatusQuandoCampoEstiverAusente() throws Exception {
    mockMvc
        .perform(
            patch("/api/usuarios/{usuarioId}/missoes/{atribuicaoId}/status", usuarioId, 1)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void naoDeveConsultarMissoesComUuidInvalido() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/missoes/hoje", "uuid-invalido")
                .with(autenticacaoUsuario()))
        .andExpect(status().isBadRequest());
  }
}
