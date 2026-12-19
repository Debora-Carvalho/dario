package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.educacao.etapa.EtapaEducativaResponse;
import br.com.dario.dto.educacao.resposta.RegistrarRespostaEducativaRequest;
import br.com.dario.dto.educacao.resposta.RespostaEducativaResponse;
import br.com.dario.dto.educacao.sessao.IniciarSessaoEducativaRequest;
import br.com.dario.dto.educacao.sessao.SessaoEducativaResponse;
import br.com.dario.enums.StatusSessaoEducativa;
import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.service.SessaoEducativaService;
import java.time.OffsetDateTime;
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

@WebMvcTest(SessaoEducativaController.class)
class SessaoEducativaControllerTest {

  private static final UUID USUARIO_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private SessaoEducativaService sessaoEducativaService;

  private RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(USUARIO_ID.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  private SessaoEducativaResponse criarRespostaSessao() {
    EtapaEducativaResponse etapa =
        new EtapaEducativaResponse(
            2, 1, TipoEtapaEducativa.PERGUNTA, "A dengue é transmitida por mosquitos?", 2, null);

    return new SessaoEducativaResponse(
        10,
        1,
        "Mitos e verdades sobre dengue",
        etapa,
        List.of(),
        StatusSessaoEducativa.EM_ANDAMENTO,
        false,
        OffsetDateTime.now(),
        null);
  }

  private RespostaEducativaResponse criarRespostaEducativa() {
    return new RespostaEducativaResponse(
        1, 10, 2, 4, "Mito", true, "A transmissão ocorre pelo mosquito.", 3, OffsetDateTime.now());
  }

  @Test
  void deveIniciarSessaoEducativa() throws Exception {
    when(sessaoEducativaService.iniciar(any(IniciarSessaoEducativaRequest.class), any()))
        .thenReturn(criarRespostaSessao());

    mockMvc
        .perform(
            post("/api/educacao/sessoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "conteudoId": 1
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.conteudoId").value(1))
        .andExpect(jsonPath("$.tituloConteudo").value("Mitos e verdades sobre dengue"))
        .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"))
        .andExpect(jsonPath("$.etapaAtual.id").value(2));

    verify(sessaoEducativaService).iniciar(any(IniciarSessaoEducativaRequest.class), any());
  }

  @Test
  void naoDeveIniciarSessaoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/educacao/sessoes")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "conteudoId": null
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveListarMinhasSessoes() throws Exception {
    when(sessaoEducativaService.listarMinhasSessoes(any()))
        .thenReturn(List.of(criarRespostaSessao()));

    mockMvc
        .perform(get("/api/educacao/sessoes").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(10))
        .andExpect(jsonPath("$[0].conteudoId").value(1))
        .andExpect(jsonPath("$[0].status").value("EM_ANDAMENTO"));

    verify(sessaoEducativaService).listarMinhasSessoes(any());
  }

  @Test
  void deveBuscarMinhaSessaoPorId() throws Exception {
    when(sessaoEducativaService.buscarMinhaSessao(eq(10), any())).thenReturn(criarRespostaSessao());

    mockMvc
        .perform(get("/api/educacao/sessoes/10").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.tituloConteudo").value("Mitos e verdades sobre dengue"))
        .andExpect(jsonPath("$.etapaAtual.tipo").value("PERGUNTA"));

    verify(sessaoEducativaService).buscarMinhaSessao(eq(10), any());
  }

  @Test
  void deveRegistrarRespostaEducativa() throws Exception {
    when(sessaoEducativaService.registrarResposta(
            eq(10), any(RegistrarRespostaEducativaRequest.class), any()))
        .thenReturn(criarRespostaEducativa());

    mockMvc
        .perform(
            post("/api/educacao/sessoes/10/respostas")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "etapaId": 2,
                      "opcaoId": 4
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.sessaoId").value(10))
        .andExpect(jsonPath("$.etapaId").value(2))
        .andExpect(jsonPath("$.opcaoId").value(4))
        .andExpect(jsonPath("$.opcaoSelecionada").value("Mito"))
        .andExpect(jsonPath("$.correta").value(true));

    verify(sessaoEducativaService)
        .registrarResposta(eq(10), any(RegistrarRespostaEducativaRequest.class), any());
  }

  @Test
  void naoDeveRegistrarRespostaComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/educacao/sessoes/10/respostas")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "etapaId": null,
                      "opcaoId": null
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveAvancarEtapaDaSessao() throws Exception {
    when(sessaoEducativaService.avancarMensagem(eq(10), any())).thenReturn(criarRespostaSessao());

    mockMvc
        .perform(post("/api/educacao/sessoes/10/avancar").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.etapaAtual.id").value(2))
        .andExpect(jsonPath("$.etapaAtual.tipo").value("PERGUNTA"));

    verify(sessaoEducativaService).avancarMensagem(eq(10), any());
  }

  @Test
  void naoDevePermitirListagemSemAutenticacao() throws Exception {
    mockMvc.perform(get("/api/educacao/sessoes")).andExpect(status().isUnauthorized());
  }
}
