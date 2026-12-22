package br.com.dario.controller;

import br.com.dario.dto.home.PainelResponse;
import br.com.dario.service.PainelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/painel")
@RequiredArgsConstructor
@Tag(name = "Painel de resultados", description = "Indicadores e atividades do usuário.")
public class PainelController {

  private final PainelService painelService;

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar painel de resultados",
      description =
          "Retorna os indicadores pessoais, a evolução mensal e a distribuição das atividades.")
  public ResponseEntity<PainelResponse> buscarPainel(@PathVariable UUID usuarioId) {
    return ResponseEntity.ok(painelService.buscarPainel(usuarioId));
  }
}
