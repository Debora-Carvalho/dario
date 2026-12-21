package br.com.dario.controller;

import br.com.dario.dto.campanha.AtualizarCampanhaParcialRequest;
import br.com.dario.dto.campanha.AtualizarCampanhaRequest;
import br.com.dario.dto.campanha.CampanhaResponse;
import br.com.dario.dto.campanha.CriarCampanhaRequest;
import br.com.dario.service.CampanhaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/campanhas")
@Tag(name = "Campanhas", description = "Gerenciamento de campanhas de saúde")
public class CampanhaController {

  private final CampanhaService campanhaService;

  public CampanhaController(CampanhaService campanhaService) {
    this.campanhaService = campanhaService;
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Cadastrar campanha")
  public ResponseEntity<CampanhaResponse> criar(@Valid @RequestBody CriarCampanhaRequest request) {
    CampanhaResponse response = campanhaService.criar(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @Operation(summary = "Listar campanhas ativas")
  public ResponseEntity<List<CampanhaResponse>> listarAtivas() {
    return ResponseEntity.ok(campanhaService.listarAtivas());
  }

  @GetMapping("/categoria/{categoria}")
  @Operation(summary = "Listar campanhas por categoria")
  public ResponseEntity<List<CampanhaResponse>> listarPorCategoria(@PathVariable String categoria) {
    return ResponseEntity.ok(campanhaService.listarPorCategoria(categoria));
  }

  @GetMapping("/periodo")
  @Operation(summary = "Listar campanhas por período")
  public ResponseEntity<List<CampanhaResponse>> listarPorPeriodo(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
    return ResponseEntity.ok(campanhaService.listarPorPeriodo(inicio, fim));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar campanha por ID")
  public ResponseEntity<CampanhaResponse> buscarPorId(@PathVariable Integer id) {
    return ResponseEntity.ok(campanhaService.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Atualizar campanha")
  public ResponseEntity<CampanhaResponse> atualizar(
      @PathVariable Integer id, @Valid @RequestBody AtualizarCampanhaRequest request) {
    return ResponseEntity.ok(campanhaService.atualizar(id, request));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Atualizar parcialmente uma campanha")
  public ResponseEntity<CampanhaResponse> atualizarParcialmente(
      @PathVariable Integer id, @Valid @RequestBody AtualizarCampanhaParcialRequest request) {
    return ResponseEntity.ok(campanhaService.atualizarParcialmente(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Desativar campanha")
  public ResponseEntity<Void> excluir(@PathVariable Integer id) {
    campanhaService.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
