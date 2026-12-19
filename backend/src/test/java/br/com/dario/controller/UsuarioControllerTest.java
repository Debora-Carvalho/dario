package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.usuario.AtualizarUsuarioParcialRequest;
import br.com.dario.dto.usuario.AtualizarUsuarioRequest;
import br.com.dario.dto.usuario.UsuarioResponse;
import br.com.dario.service.AuthorizationService;
import br.com.dario.service.UsuarioService;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

  private static final UUID USUARIO_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private UsuarioService usuarioService;

  @MockitoBean private AuthorizationService authorizationService;

  private org.springframework.test.web.servlet.request.RequestPostProcessor autenticacaoUsuario() {
    return jwt()
        .jwt(token -> token.subject(USUARIO_ID.toString()))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }

  private UsuarioResponse criarResposta() {
    return new UsuarioResponse(
        USUARIO_ID,
        "Maria Silva",
        "maria@email.com",
        LocalDate.of(1998, 5, 20),
        "01001-000",
        "SP",
        "São Paulo",
        -23.5505,
        -46.6333,
        "Feminino",
        "avatar_01",
        false,
        LocalDate.of(2026, 12, 17));
  }

  @Test
  void deveConsultarMeuPerfil() throws Exception {
    when(usuarioService.buscarPorId(USUARIO_ID)).thenReturn(criarResposta());

    mockMvc
        .perform(get("/api/usuarios/me").with(autenticacaoUsuario()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(USUARIO_ID.toString()))
        .andExpect(jsonPath("$.nome").value("Maria Silva"))
        .andExpect(jsonPath("$.email").value("maria@email.com"))
        .andExpect(jsonPath("$.cidade").value("São Paulo"))
        .andExpect(jsonPath("$.isAdmin").value(false))
        .andExpect(jsonPath("$.senha").doesNotExist());

    verify(usuarioService).buscarPorId(USUARIO_ID);
  }

  @Test
  void naoDeveConsultarMeuPerfilSemAutenticacao() throws Exception {
    mockMvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void deveAtualizarMeuPerfil() throws Exception {
    when(usuarioService.atualizar(
            org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            put("/api/usuarios/me")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "nome": "Maria Silva",
                      "email": "maria@email.com",
                      "dataNascimento": "1998-05-20",
                      "cep": "01001-000",
                      "estado": "SP",
                      "cidade": "São Paulo",
                      "latitude": -23.5505,
                      "longitude": -46.6333,
                      "genero": "Feminino",
                      "avatarId": "avatar_01"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Maria Silva"));

    verify(usuarioService)
        .atualizar(org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioRequest.class));
  }

  @Test
  void naoDeveAtualizarMeuPerfilComDadosInvalidos() throws Exception {
    mockMvc
        .perform(
            put("/api/usuarios/me")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "nome": "",
                      "email": "email-invalido",
                      "dataNascimento": null
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deveAtualizarMeuPerfilParcialmente() throws Exception {
    when(usuarioService.atualizarParcial(
            org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioParcialRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/usuarios/me")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "cidade": "Santos"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Maria Silva"));

    verify(usuarioService)
        .atualizarParcial(
            org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioParcialRequest.class));
  }

  @Test
  void devePermitirRemoverCampoOpcionalDoPerfil() throws Exception {
    when(usuarioService.atualizarParcial(
            org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioParcialRequest.class)))
        .thenReturn(criarResposta());

    mockMvc
        .perform(
            patch("/api/usuarios/me")
                .with(autenticacaoUsuario())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "cep": null
                    }
                    """))
        .andExpect(status().isOk());

    verify(usuarioService)
        .atualizarParcial(
            org.mockito.ArgumentMatchers.eq(USUARIO_ID), any(AtualizarUsuarioParcialRequest.class));
  }

  @Test
  void naoDeveAtualizarMeuPerfilSemAutenticacao() throws Exception {
    mockMvc
        .perform(
            patch("/api/usuarios/me")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "cidade": "Santos"
                    }
                    """))
        .andExpect(status().isUnauthorized());
  }
}
