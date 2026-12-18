package br.com.dario.service;

import br.com.dario.dto.auth.LoginRequest;
import br.com.dario.dto.auth.LoginResponse;
import br.com.dario.model.Usuario;
import br.com.dario.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

  private final AuthenticationManager authenticationManager;
  private final UsuarioRepository usuarioRepository;
  private final JwtService jwtService;

  public AuthService(
      AuthenticationManager authenticationManager,
      UsuarioRepository usuarioRepository,
      JwtService jwtService) {
    this.authenticationManager = authenticationManager;
    this.usuarioRepository = usuarioRepository;
    this.jwtService = jwtService;
  }

  public LoginResponse login(LoginRequest request) {

    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.senha()));

    Usuario usuario =
        usuarioRepository
            .findByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

    String token = jwtService.gerarToken(usuario);

    return new LoginResponse(
        "Bearer",
        token,
        jwtService.getTempoExpiracaoSegundos(),
        usuario.getId(),
        usuario.getNome(),
        usuario.getEmail(),
        usuario.isAdmin());
  }
}
