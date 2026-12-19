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

import br.com.dario.dto.evento.AtualizarEventoParcialRequest;
import br.com.dario.dto.evento.AtualizarEventoRequest;
import br.com.dario.dto.evento.CriarEventoRequest;
import br.com.dario.dto.evento.EventoResponse;
import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import br.com.dario.service.EventoService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventoController.class)
class EventoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private EventoService eventoService;

  private final UUID usuarioId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

  private EventoResponse criarResposta() {
    return new EventoResponse(
        1,
        usuarioId,
        "Consulta médica",
        "Consulta de rotina.",
        CategoriaEvento.CONSULTA_MEDICA,
        LocalDate.of(2027, 1, 15),
        LocalTime.of(14, 30),
        "UBS Central",
        VisibilidadeEvento.PRIVADO,
        true);
  }

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(
            new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
  }

  @Test
  void deveCadastrarEvento() throws Exception {
    when(eventoService.criar(eq(usuarioId), any(CriarEventoRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/eventos", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Consulta médica",
                      "descricao": "Consulta de rotina.",
                      "categoria": "CONSULTA_MEDICA",
                      "data": "2027-01-15",
                      "horario": "14:30:00",
                      "localEvento": "UBS Central",
                      "visibilidade": "PRIVADO"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Consulta médica"))
        .andExpect(jsonPath("$.categoria").value("CONSULTA_MEDICA"))
        .andExpect(jsonPath("$.visibilidade").value("PRIVADO"));

    verify(eventoService).criar(eq(usuarioId), any(CriarEventoRequest.class));
  }

  @Test
  void naoDeveCadastrarEventoComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            post("/api/usuarios/{usuarioId}/eventos", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "",
                      "descricao": "",
                      "categoria": null,
                      "data": null,
                      "horario": null,
                      "localEvento": ""
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveListarEventosDoUsuario() throws Exception {
    when(eventoService.listarPorUsuario(usuarioId)).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/eventos", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].titulo").value("Consulta médica"));

    verify(eventoService).listarPorUsuario(usuarioId);
  }

  @Test
  void deveListarEventosPublicos() throws Exception {
    when(eventoService.listarPublicos()).thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/eventos/publicos", usuarioId)
                .with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(1));

    verify(eventoService).listarPublicos();
  }

  @Test
  void deveListarEventosPorPeriodo() throws Exception {
    LocalDate inicio = LocalDate.of(2027, 1, 1);
    LocalDate fim = LocalDate.of(2027, 1, 31);

    when(eventoService.listarPorPeriodo(usuarioId, inicio, fim))
        .thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/eventos/periodo", usuarioId)
                .with(autenticacaoUsuario())
                .param("inicio", "2027-01-01")
                .param("fim", "2027-01-31"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));

    verify(eventoService).listarPorPeriodo(usuarioId, inicio, fim);
  }

  @Test
  void deveListarEventosPorCategoria() throws Exception {
    when(eventoService.listarPorCategoria(usuarioId, CategoriaEvento.CONSULTA_MEDICA))
        .thenReturn(List.of(criarResposta()));

    mockMvc
        .perform(
            get(
                    "/api/usuarios/{usuarioId}/eventos/categoria/{categoria}",
                    usuarioId,
                    "CONSULTA_MEDICA")
                .with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].categoria").value("CONSULTA_MEDICA"));

    verify(eventoService).listarPorCategoria(usuarioId, CategoriaEvento.CONSULTA_MEDICA);
  }

  @Test
  void deveBuscarEventoPorId() throws Exception {
    when(eventoService.buscarPorId(1, usuarioId)).thenReturn(criarResposta());

    mockMvc
        .perform(get("/api/usuarios/{usuarioId}/eventos/1", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Consulta médica"));

    verify(eventoService).buscarPorId(1, usuarioId);
  }

  @Test
  void deveAtualizarEvento() throws Exception {
    when(eventoService.atualizar(eq(1), eq(usuarioId), any(AtualizarEventoRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            put("/api/usuarios/{usuarioId}/eventos/1", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Consulta médica",
                      "descricao": "Consulta de rotina.",
                      "categoria": "CONSULTA_MEDICA",
                      "data": "2027-01-15",
                      "horario": "14:30:00",
                      "localEvento": "UBS Central",
                      "visibilidade": "PRIVADO"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.titulo").value("Consulta médica"));

    verify(eventoService).atualizar(eq(1), eq(usuarioId), any(AtualizarEventoRequest.class));
  }

  @Test
  void deveAtualizarEventoParcialmente() throws Exception {
    when(eventoService.atualizarParcialmente(
            eq(1), eq(usuarioId), any(AtualizarEventoParcialRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/usuarios/{usuarioId}/eventos/1", usuarioId)
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "titulo": "Consulta atualizada"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));

    verify(eventoService)
        .atualizarParcialmente(eq(1), eq(usuarioId), any(AtualizarEventoParcialRequest.class));
  }

  @Test
  void deveExcluirEvento() throws Exception {
    mockMvc
        .perform(
            delete("/api/usuarios/{usuarioId}/eventos/1", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isNoContent());

    verify(eventoService).excluir(1, usuarioId);
  }
}
