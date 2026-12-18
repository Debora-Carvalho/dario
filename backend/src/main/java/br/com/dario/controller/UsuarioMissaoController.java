package br.com.dario.controller;

import br.com.dario.dto.missao.AtualizarStatusMissaoRequest;
import br.com.dario.dto.missao.UsuarioMissaoResponse;
import br.com.dario.service.UsuarioMissaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/missoes")
@Tag(
    name = "Missões dos usuários",
    description = "Atribuição e acompanhamento das missões dos usuários.")
public class UsuarioMissaoController {

  private final UsuarioMissaoService usuarioMissaoService;

  public UsuarioMissaoController(UsuarioMissaoService usuarioMissaoService) {
    this.usuarioMissaoService = usuarioMissaoService;
  }

  @GetMapping("/hoje")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar missões do dia",
      description = "Atribui automaticamente as missões na primeira consulta do dia.")
  public ResponseEntity<List<UsuarioMissaoResponse>> buscarMissoesDoDia(
      @PathVariable UUID usuarioId) {

    return ResponseEntity.ok(usuarioMissaoService.buscarMissoesDoDia(usuarioId));
  }

  @PatchMapping("/{atribuicaoId}/status")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Atualizar status de uma missão atribuída")
  public ResponseEntity<UsuarioMissaoResponse> atualizarStatus(
      @PathVariable UUID usuarioId,
      @PathVariable Integer atribuicaoId,
      @Valid @RequestBody AtualizarStatusMissaoRequest request) {

    return ResponseEntity.ok(
        usuarioMissaoService.atualizarStatus(usuarioId, atribuicaoId, request));
  }
}
