package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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

import br.com.dario.dto.exercicio.AtualizarExercicioParcialRequest;
import br.com.dario.dto.exercicio.ExercicioResponse;
import br.com.dario.service.ExercicioService;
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

@WebMvcTest(ExercicioController.class)
class ExercicioControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ExercicioService exercicioService;

  private final UUID usuarioId = UUID.randomUUID();

  private RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  private ExercicioResponse criarResponse() {
    return new ExercicioResponse(
        1,
        usuarioId,
        "Caminhada",
        "Caminhada leve ao ar livre.",
        "CARDIO",
        30,
        "INICIANTE",
        null,
        "PERNAS",
        null,
        "PUBLICO",
        true,
        false);
  }

  @Test
  void deveCriarExercicio() throws Exception {

    when(exercicioService.criar(eq(usuarioId), any())).thenReturn(criarResponse());

    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/exercicios", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "nome": "Caminhada",
                      "descricao": "Caminhada leve ao ar livre.",
                      "categoria": "CARDIO",
                      "duracaoMinutos": 30,
                      "dificuldade": "INICIANTE",
                      "regiaoCorporal": "PERNAS",
                      "visibilidade": "PUBLICO"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.nome").value("Caminhada"))
        .andExpect(jsonPath("$.oficial").value(false));
  }

  @Test
  void deveListarExerciciosDisponiveis() throws Exception {

    when(exercicioService.listarDisponiveis(usuarioId)).thenReturn(List.of(criarResponse()));

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/exercicios", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].nome").value("Caminhada"));
  }

  @Test
  void deveBuscarExercicioPorId() throws Exception {

    when(exercicioService.buscarPorId(1, usuarioId)).thenReturn(criarResponse());

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/exercicios/{id}", usuarioId, 1)
                .with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.nome").value("Caminhada"));
  }

  @Test
  void deveAtualizarExercicio() throws Exception {

    ExercicioResponse response =
        new ExercicioResponse(
            1,
            usuarioId,
            "Corrida",
            "Corrida leve.",
            "CARDIO",
            40,
            "INTERMEDIARIO",
            null,
            "PERNAS",
            null,
            "PUBLICO",
            true,
            false);

    when(exercicioService.atualizar(eq(1), eq(usuarioId), any())).thenReturn(response);

    mockMvc
        .perform(
            put("/api/usuarios/{usuarioId}/exercicios/{id}", usuarioId, 1)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "nome": "Corrida",
                      "descricao": "Corrida leve.",
                      "categoria": "CARDIO",
                      "duracaoMinutos": 40,
                      "dificuldade": "INTERMEDIARIO",
                      "regiaoCorporal": "PERNAS",
                      "visibilidade": "PUBLICO"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Corrida"))
        .andExpect(jsonPath("$.duracaoMinutos").value(40));
  }

  @Test
  void deveAtualizarExercicioParcialmente() throws Exception {

    when(exercicioService.atualizarParcial(
            eq(1), eq(usuarioId), any(AtualizarExercicioParcialRequest.class)))
        .thenReturn(criarResponse());

    mockMvc
        .perform(
            patch("/api/usuarios/{usuarioId}/exercicios/{id}", usuarioId, 1)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Caminhada atualizada\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));
  }

  @Test
  void deveRetornarBadRequestAoCriarExercicioInvalido() throws Exception {

    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/exercicios", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "nome": "",
                      "descricao": "",
                      "categoria": "CARDIO",
                      "duracaoMinutos": 0,
                      "dificuldade": "FACIL",
                      "regiaoCorporal": "",
                      "visibilidade": "PUBLICO"
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveExcluirExercicio() throws Exception {

    doNothing().when(exercicioService).excluir(1, usuarioId);

    mockMvc
        .perform(
            delete("/api/usuarios/{usuarioId}/exercicios/{id}", usuarioId, 1)
                .with(autenticacaoUsuario()))
        .andExpect(status().isNoContent());

    verify(exercicioService).excluir(1, usuarioId);
  }
}
