package br.com.dario.controller;

import br.com.dario.dto.evento.AtualizarEventoParcialRequest;
import br.com.dario.dto.evento.AtualizarEventoRequest;
import br.com.dario.dto.evento.CriarEventoRequest;
import br.com.dario.dto.evento.EventoResponse;
import br.com.dario.enums.CategoriaEvento;
import br.com.dario.service.EventoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/eventos")
@Tag(name = "Eventos", description = "Gerenciamento de eventos dos usuários")
public class EventoController {

  private final EventoService eventoService;

  public EventoController(EventoService eventoService) {
    this.eventoService = eventoService;
  }

  @PostMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Cadastrar evento")
  public ResponseEntity<EventoResponse> criar(
      @PathVariable UUID usuarioId, @Valid @RequestBody CriarEventoRequest request) {

    EventoResponse response = eventoService.criar(usuarioId, request);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Listar eventos do usuário")
  public ResponseEntity<List<EventoResponse>> listarPorUsuario(@PathVariable UUID usuarioId) {

    return ResponseEntity.ok(eventoService.listarPorUsuario(usuarioId));
  }

  @GetMapping("/publicos")
  @Operation(summary = "Listar eventos públicos")
  public ResponseEntity<List<EventoResponse>> listarPublicos(@PathVariable UUID usuarioId) {

    return ResponseEntity.ok(eventoService.listarPublicos());
  }

  @GetMapping("/periodo")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Listar eventos por período")
  public ResponseEntity<List<EventoResponse>> listarPorPeriodo(
      @PathVariable UUID usuarioId,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {

    return ResponseEntity.ok(eventoService.listarPorPeriodo(usuarioId, inicio, fim));
  }

  @GetMapping("/categoria/{categoria}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Listar eventos por categoria")
  public ResponseEntity<List<EventoResponse>> listarPorCategoria(
      @PathVariable UUID usuarioId, @PathVariable CategoriaEvento categoria) {

    return ResponseEntity.ok(eventoService.listarPorCategoria(usuarioId, categoria));
  }

  @GetMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Buscar evento por ID")
  public ResponseEntity<EventoResponse> buscarPorId(
      @PathVariable UUID usuarioId, @PathVariable Integer id) {

    return ResponseEntity.ok(eventoService.buscarPorId(id, usuarioId));
  }

  @PutMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Atualizar evento")
  public ResponseEntity<EventoResponse> atualizar(
      @PathVariable UUID usuarioId,
      @PathVariable Integer id,
      @Valid @RequestBody AtualizarEventoRequest request) {

    return ResponseEntity.ok(eventoService.atualizar(id, usuarioId, request));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Atualizar parcialmente um evento")
  public ResponseEntity<EventoResponse> atualizarParcialmente(
      @PathVariable UUID usuarioId,
      @PathVariable Integer id,
      @Valid @RequestBody AtualizarEventoParcialRequest request) {

    return ResponseEntity.ok(eventoService.atualizarParcialmente(id, usuarioId, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(summary = "Excluir evento")
  public ResponseEntity<Void> excluir(@PathVariable UUID usuarioId, @PathVariable Integer id) {

    eventoService.excluir(id, usuarioId);

    return ResponseEntity.noContent().build();
  }
}
