package br.com.dario.controller;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.service.AuthorizationService;
import br.com.dario.service.MissaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
@Tag(name = "Missões", description = "Gerenciamento de missões pessoais e oficiais.")
public class MissaoController {

  private final MissaoService missaoService;
  private final AuthorizationService authorizationService;

  public MissaoController(MissaoService missaoService, AuthorizationService authorizationService) {
    this.missaoService = missaoService;
    this.authorizationService = authorizationService;
  }

  @PostMapping
  @Operation(summary = "Cadastrar uma missão pessoal ou oficial")
  public ResponseEntity<MissaoResponse> criar(
      @Valid @RequestBody CriarMissaoRequest request, Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    return ResponseEntity.status(HttpStatus.CREATED)
        .body(missaoService.criar(request, usuarioId, administrador));
  }

  @GetMapping
  @Operation(summary = "Listar missões visíveis ao usuário")
  public ResponseEntity<List<MissaoResponse>> listarTodas(Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    return ResponseEntity.ok(missaoService.listarTodas(usuarioId, administrador));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar missão por ID")
  public ResponseEntity<MissaoResponse> buscarPorId(
      @PathVariable Integer id, Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    return ResponseEntity.ok(missaoService.buscarPorId(id, usuarioId, administrador));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Atualizar uma missão")
  public ResponseEntity<MissaoResponse> atualizar(
      @PathVariable Integer id,
      @Valid @RequestBody AtualizarMissaoRequest request,
      Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    return ResponseEntity.ok(missaoService.atualizar(id, request, usuarioId, administrador));
  }

  @PatchMapping("/{id}")
  @Operation(summary = "Atualizar parcialmente uma missão")
  public ResponseEntity<MissaoResponse> atualizarParcial(
      @PathVariable Integer id,
      @Valid @RequestBody AtualizarMissaoParcialRequest request,
      Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    return ResponseEntity.ok(missaoService.atualizarParcial(id, request, usuarioId, administrador));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Desativar uma missão")
  public ResponseEntity<Void> excluir(@PathVariable Integer id, Authentication authentication) {

    UUID usuarioId = obterUsuarioId(authentication);
    boolean administrador = authorizationService.isAdmin(authentication);

    missaoService.excluir(id, usuarioId, administrador);

    return ResponseEntity.noContent().build();
  }

  private UUID obterUsuarioId(Authentication authentication) {
    return UUID.fromString(authentication.getName());
  }
}
