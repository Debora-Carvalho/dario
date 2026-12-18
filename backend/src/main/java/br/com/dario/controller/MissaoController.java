package br.com.dario.controller;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.service.MissaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/missoes")
@Tag(name = "Missões", description = "Gerenciamento do catálogo de missões.")
public class MissaoController {

  private final MissaoService missaoService;

  public MissaoController(MissaoService missaoService) {
    this.missaoService = missaoService;
  }

  @PostMapping
  @Operation(summary = "Cadastrar uma missão")
  public ResponseEntity<MissaoResponse> criar(@Valid @RequestBody CriarMissaoRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.criar(request));
  }

  @GetMapping
  @Operation(summary = "Listar todas as missões")
  public ResponseEntity<List<MissaoResponse>> listarTodas() {
    return ResponseEntity.ok(missaoService.listarTodas());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar missão por ID")
  public ResponseEntity<MissaoResponse> buscarPorId(@PathVariable Integer id) {
    return ResponseEntity.ok(missaoService.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Atualizar uma missão")
  public ResponseEntity<MissaoResponse> atualizar(
      @PathVariable Integer id, @Valid @RequestBody AtualizarMissaoRequest request) {
    return ResponseEntity.ok(missaoService.atualizar(id, request));
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Atualizar parcialmente uma missão")
  public ResponseEntity<MissaoResponse> atualizarParcial(
      @PathVariable Integer id, @Valid @RequestBody AtualizarMissaoParcialRequest request) {
    return ResponseEntity.ok(missaoService.atualizarParcial(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Desativar uma missão")
  public ResponseEntity<Void> excluir(@PathVariable Integer id) {
    missaoService.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
