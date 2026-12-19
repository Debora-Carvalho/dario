package br.com.dario.controller;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import br.com.dario.dto.mapa.LocalMapaResponse;
import br.com.dario.service.MapaService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(MapaController.class)
class MapaControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MapaService mapaService;

  private UUID usuarioId;

  @BeforeEach
  void configurar() {
    usuarioId = UUID.randomUUID();
  }

  private RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(usuarioId.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  @Test
  void deveBuscarLocaisProximosComRaioPadrao() throws Exception {
    LocalMapaResponse local =
        new LocalMapaResponse(
            "node/123",
            "Unidade de Saúde",
            "health",
            "clinic",
            -23.5505,
            -46.6333,
            "Rua Exemplo, 100",
            "");

    when(mapaService.buscarLocaisProximos(usuarioId, 5)).thenReturn(List.of(local));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("node/123"))
        .andExpect(jsonPath("$[0].nome").value("Unidade de Saúde"))
        .andExpect(jsonPath("$[0].categoria").value("health"))
        .andExpect(jsonPath("$[0].tipo").value("clinic"));

    verify(mapaService).buscarLocaisProximos(usuarioId, 5);
  }

  @Test
  void deveBuscarLocaisComRaioInformado() throws Exception {
    when(mapaService.buscarLocaisProximos(usuarioId, 10)).thenReturn(List.of());

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId)
                .with(autenticacaoUsuario())
                .param("raioKm", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(mapaService).buscarLocaisProximos(usuarioId, 10);
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoExistiremLocais() throws Exception {
    when(mapaService.buscarLocaisProximos(usuarioId, 5)).thenReturn(List.of());

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
  }

  @Test
  void deveRetornar404QuandoUsuarioNaoExistir() throws Exception {
    when(mapaService.buscarLocaisProximos(usuarioId, 5))
        .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isNotFound());
  }

  @Test
  void deveRetornar422QuandoUsuarioNaoPossuirCoordenadas() throws Exception {
    when(mapaService.buscarLocaisProximos(usuarioId, 5))
        .thenThrow(
            new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY, "O usuário não possui coordenadas cadastradas."));

    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId).with(autenticacaoUsuario()))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void deveRetornar400QuandoRaioForMenorQueUm() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId)
                .with(autenticacaoUsuario())
                .param("raioKm", "0"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(mapaService);
  }

  @Test
  void deveRetornar400QuandoRaioForMaiorQueVinte() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId)
                .with(autenticacaoUsuario())
                .param("raioKm", "21"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(mapaService);
  }

  @Test
  void deveRetornar400QuandoRaioNaoForNumerico() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", usuarioId)
                .with(autenticacaoUsuario())
                .param("raioKm", "abc"))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(mapaService);
  }

  @Test
  void deveRetornar400QuandoUuidForInvalido() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios/{usuarioId}/mapa/locais", "uuid-invalido")
                .with(autenticacaoUsuario()))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(mapaService);
  }
}
