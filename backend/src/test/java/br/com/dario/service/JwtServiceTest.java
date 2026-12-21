package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.dario.model.Usuario;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

  @Mock private JwtEncoder jwtEncoder;

  @InjectMocks private JwtService jwtService;

  private Usuario usuario;
  private UUID usuarioId;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();
    usuario = mock(Usuario.class);
  }

  @Test
  void deveGerarTokenJwtComSucesso() {
    configurarUsuario(false);

    Jwt jwt =
        Jwt.withTokenValue("jwt-gerado")
            .header("alg", "HS256")
            .subject(usuarioId.toString())
            .claim("email", "teste@dario.com")
            .claim("roles", List.of("ROLE_USER"))
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(900))
            .build();

    when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

    String token = jwtService.gerarToken(usuario);

    assertNotNull(token);
    assertEquals("jwt-gerado", token);
  }

  @Test
  void deveGerarTokenComIdentificacaoEPermissaoDoUsuario() {
    configurarUsuario(false);
    configurarTokenSimulado();

    jwtService.gerarToken(usuario);

    ArgumentCaptor<JwtEncoderParameters> captor =
        ArgumentCaptor.forClass(JwtEncoderParameters.class);

    org.mockito.Mockito.verify(jwtEncoder).encode(captor.capture());

    JwtClaimsSet claims = captor.getValue().getClaims();

    assertEquals("dario-api", claims.getClaimAsString("iss"));
    assertEquals(usuarioId.toString(), claims.getSubject());
    assertEquals("teste@dario.com", claims.getClaim("email"));
    assertEquals(List.of("ROLE_USER"), claims.getClaim("roles"));
  }

  @Test
  void deveGerarTokenComPermissaoDeAdministrador() {
    configurarUsuario(true);
    configurarTokenSimulado();

    jwtService.gerarToken(usuario);

    ArgumentCaptor<JwtEncoderParameters> captor =
        ArgumentCaptor.forClass(JwtEncoderParameters.class);

    org.mockito.Mockito.verify(jwtEncoder).encode(captor.capture());

    JwtClaimsSet claims = captor.getValue().getClaims();

    assertEquals(List.of("ROLE_ADMIN"), claims.getClaim("roles"));
  }

  @Test
  void deveGerarTokenComValidadeDeQuinzeMinutos() {
    configurarUsuario(false);
    configurarTokenSimulado();

    jwtService.gerarToken(usuario);

    ArgumentCaptor<JwtEncoderParameters> captor =
        ArgumentCaptor.forClass(JwtEncoderParameters.class);

    org.mockito.Mockito.verify(jwtEncoder).encode(captor.capture());

    JwtClaimsSet claims = captor.getValue().getClaims();

    long validadeSegundos =
        Duration.between(claims.getIssuedAt(), claims.getExpiresAt()).toSeconds();

    assertEquals(28800L, validadeSegundos);
    assertTrue(claims.getExpiresAt().isAfter(claims.getIssuedAt()));
  }

  @Test
  void deveRetornarTempoDeExpiracaoEmSegundos() {
    assertEquals(28800L, jwtService.getTempoExpiracaoSegundos());
  }

  private void configurarUsuario(boolean admin) {
    when(usuario.getId()).thenReturn(usuarioId);
    when(usuario.getEmail()).thenReturn("teste@dario.com");
    when(usuario.isAdmin()).thenReturn(admin);
  }

  private void configurarTokenSimulado() {
    Instant agora = Instant.now();

    Jwt jwt =
        Jwt.withTokenValue("jwt-teste")
            .header("alg", "HS256")
            .subject(usuarioId.toString())
            .issuedAt(agora)
            .expiresAt(agora.plusSeconds(28800))
            .build();

    when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);
  }
}
