package br.com.dario.controller;

import br.com.dario.dto.atividadefisica.AtividadeFisicaResponse;
import br.com.dario.dto.atividadefisica.RegistrarAtividadeFisicaRequest;
import br.com.dario.service.AtividadeFisicaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/atividades-fisicas")
public class AtividadeFisicaController {

  private final AtividadeFisicaService atividadeFisicaService;

  public AtividadeFisicaController(AtividadeFisicaService atividadeFisicaService) {
    this.atividadeFisicaService = atividadeFisicaService;
  }

  @PostMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<AtividadeFisicaResponse> registrar(
      @PathVariable UUID usuarioId, @Valid @RequestBody RegistrarAtividadeFisicaRequest request) {

    return ResponseEntity.status(HttpStatus.CREATED)
        .body(atividadeFisicaService.registrar(usuarioId, request));
  }

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<List<AtividadeFisicaResponse>> listar(@PathVariable UUID usuarioId) {

    return ResponseEntity.ok(atividadeFisicaService.listar(usuarioId));
  }

  @GetMapping("/{atividadeId}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<AtividadeFisicaResponse> buscarPorId(
      @PathVariable UUID usuarioId, @PathVariable Integer atividadeId) {

    return ResponseEntity.ok(atividadeFisicaService.buscarPorId(atividadeId, usuarioId));
  }
}
