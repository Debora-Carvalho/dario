package br.com.dario.service;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service("authorizationService")
public class AuthorizationService {

  public boolean isOwnerOrAdmin(UUID usuarioId, Authentication authentication) {

    if (usuarioId == null || authentication == null || !authentication.isAuthenticated()) {
      return false;
    }

    boolean isAdmin =
        authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

    if (isAdmin) {
      return true;
    }

    try {
      UUID usuarioAutenticado = UUID.fromString(authentication.getName());

      return usuarioAutenticado.equals(usuarioId);

    } catch (IllegalArgumentException exception) {
      return false;
    }
  }

  public boolean isAdmin(Authentication authentication) {

    if (authentication == null || !authentication.isAuthenticated()) {
      return false;
    }

    return authentication.getAuthorities().stream()
        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
  }
}
