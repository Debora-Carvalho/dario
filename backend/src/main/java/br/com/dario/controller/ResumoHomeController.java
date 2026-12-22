package br.com.dario.controller;

import br.com.dario.dto.home.ResumoHomeResponse;
import br.com.dario.service.ResumoHomeService;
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
@RequestMapping("/api/usuarios/{usuarioId}/resumo")
@RequiredArgsConstructor
@Tag(name = "Resumo da Home", description = "Indicadores de progresso do usuário.")
public class ResumoHomeController {

  private final ResumoHomeService resumoHomeService;

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar resumo da Home",
      description = "Retorna XP total, missões concluídas, total de dias ativos e sequência atual.")
  public ResponseEntity<ResumoHomeResponse> buscarResumo(@PathVariable UUID usuarioId) {
    return ResponseEntity.ok(resumoHomeService.buscarResumo(usuarioId));
  }
}
