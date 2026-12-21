package br.com.dario.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.dario.dto.auth.LoginRequest;
import br.com.dario.dto.auth.LoginResponse;
import br.com.dario.exception.GlobalExceptionHandler;
import br.com.dario.service.AuthService;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock private AuthService authService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    AuthController authController = new AuthController(authService);

    mockMvc =
        MockMvcBuilders.standaloneSetup(authController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void deveRealizarLoginComSucesso() throws Exception {
    UUID usuarioId = UUID.randomUUID();

    LoginResponse response =
        new LoginResponse(
            "Bearer", "jwt-teste", 28800L, usuarioId, "Usuário Teste", "teste@dario.com", false);

    when(authService.login(any(LoginRequest.class))).thenReturn(response);

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "teste@dario.com",
                      "senha": "senha123"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.accessToken").value("jwt-teste"))
        .andExpect(jsonPath("$.expiresIn").value(28800))
        .andExpect(jsonPath("$.usuarioId").value(usuarioId.toString()))
        .andExpect(jsonPath("$.nome").value("Usuário Teste"))
        .andExpect(jsonPath("$.email").value("teste@dario.com"))
        .andExpect(jsonPath("$.admin").value(false));

    verify(authService).login(new LoginRequest("teste@dario.com", "senha123"));
  }

  @Test
  void naoDeveRealizarLoginComEmailInvalido() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "email-invalido",
                      "senha": "senha123"
                    }
                    """))
        .andExpect(status().isBadRequest());

    verify(authService, never()).login(any(LoginRequest.class));
  }

  @Test
  void naoDeveRealizarLoginSemSenha() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "teste@dario.com"
                    }
                    """))
        .andExpect(status().isBadRequest());

    verify(authService, never()).login(any(LoginRequest.class));
  }

  @Test
  void deveRetornarUnauthorizedQuandoCredenciaisForemInvalidas() throws Exception {
    when(authService.login(any(LoginRequest.class)))
        .thenThrow(
            new org.springframework.security.authentication.BadCredentialsException(
                "Credenciais inválidas."));

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "email": "teste@dario.com",
                        "senha": "senhaerrada"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.erro").value("Unauthorized"))
        .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
  }
}
