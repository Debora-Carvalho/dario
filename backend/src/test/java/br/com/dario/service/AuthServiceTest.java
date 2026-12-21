package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.dto.auth.LoginRequest;
import br.com.dario.dto.auth.LoginResponse;
import br.com.dario.model.Usuario;
import br.com.dario.repository.UsuarioRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private AuthenticationManager authenticationManager;

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private JwtService jwtService;

  @InjectMocks private AuthService authService;

  private Usuario usuario;
  private UUID usuarioId;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = org.mockito.Mockito.mock(Usuario.class);

    org.mockito.Mockito.lenient().when(usuario.getId()).thenReturn(usuarioId);
    org.mockito.Mockito.lenient().when(usuario.getNome()).thenReturn("Usuário Teste");
    org.mockito.Mockito.lenient().when(usuario.getEmail()).thenReturn("teste@dario.com");
    org.mockito.Mockito.lenient().when(usuario.isAdmin()).thenReturn(false);
  }

  @Test
  void deveRealizarLoginComSucesso() {
    LoginRequest request = new LoginRequest("teste@dario.com", "senha123");

    when(usuarioRepository.findByEmail("teste@dario.com")).thenReturn(Optional.of(usuario));

    when(jwtService.gerarToken(usuario)).thenReturn("jwt-teste");

    when(jwtService.getTempoExpiracaoSegundos()).thenReturn(28800L);

    LoginResponse response = authService.login(request);

    assertEquals("Bearer", response.tokenType());
    assertEquals("jwt-teste", response.accessToken());
    assertEquals(28800L, response.expiresIn());
    assertEquals(usuarioId, response.usuarioId());
    assertEquals("Usuário Teste", response.nome());
    assertEquals("teste@dario.com", response.email());
    assertEquals(false, response.admin());

    verify(authenticationManager).authenticate(any());
    verify(usuarioRepository).findByEmail("teste@dario.com");
    verify(jwtService).gerarToken(usuario);
  }

  @Test
  void naoDeveRealizarLoginComSenhaIncorreta() {
    LoginRequest request = new LoginRequest("teste@dario.com", "senhaerrada");

    when(authenticationManager.authenticate(any()))
        .thenThrow(new BadCredentialsException("Credenciais inválidas."));

    assertThrows(BadCredentialsException.class, () -> authService.login(request));

    verify(usuarioRepository, never()).findByEmail(any());
    verify(jwtService, never()).gerarToken(any());
  }

  @Test
  void naoDeveRealizarLoginQuandoUsuarioNaoExiste() {
    LoginRequest request = new LoginRequest("inexistente@dario.com", "senha123");

    when(usuarioRepository.findByEmail("inexistente@dario.com")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> authService.login(request));

    verify(authenticationManager).authenticate(any());
    verify(jwtService, never()).gerarToken(any());
  }

  @Test
  void deveRetornarDadosDeAdministradorNoLogin() {
    LoginRequest request = new LoginRequest("admin@dario.com", "senha123");

    when(usuario.isAdmin()).thenReturn(true);

    when(usuarioRepository.findByEmail("admin@dario.com")).thenReturn(Optional.of(usuario));

    when(usuario.getEmail()).thenReturn("admin@dario.com");

    when(jwtService.gerarToken(usuario)).thenReturn("jwt-admin");

    when(jwtService.getTempoExpiracaoSegundos()).thenReturn(28800L);

    LoginResponse response = authService.login(request);

    assertEquals(true, response.admin());
    assertEquals("jwt-admin", response.accessToken());
  }
}
