package br.com.dario.service;

import br.com.dario.model.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private static final long TEMPO_EXPIRACAO_MINUTOS = 480;

  private final JwtEncoder jwtEncoder;

  public JwtService(JwtEncoder jwtEncoder) {
    this.jwtEncoder = jwtEncoder;
  }

  public String gerarToken(Usuario usuario) {
    Instant agora = Instant.now();
    Instant expiracao = agora.plus(TEMPO_EXPIRACAO_MINUTOS, ChronoUnit.MINUTES);

    String permissao = usuario.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";

    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer("dario-api")
            .issuedAt(agora)
            .expiresAt(expiracao)
            .subject(usuario.getId().toString())
            .claim("email", usuario.getEmail())
            .claim("roles", List.of(permissao))
            .build();

    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

    return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  public long getTempoExpiracaoSegundos() {
    return TEMPO_EXPIRACAO_MINUTOS * 60;
  }
}
