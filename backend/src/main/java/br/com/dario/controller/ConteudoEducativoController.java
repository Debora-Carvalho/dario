package br.com.dario.controller;

import br.com.dario.dto.educacao.conteudo.AtualizarConteudoEducativoParcialRequest;
import br.com.dario.dto.educacao.conteudo.AtualizarConteudoEducativoRequest;
import br.com.dario.dto.educacao.conteudo.ConteudoEducativoResponse;
import br.com.dario.dto.educacao.conteudo.CriarConteudoEducativoRequest;
import br.com.dario.service.ConteudoEducativoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/educacao/conteudos")
@RequiredArgsConstructor
public class ConteudoEducativoController {

  private final ConteudoEducativoService conteudoEducativoService;

  @GetMapping("/ativos")
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<List<ConteudoEducativoResponse>> listarDisponiveis() {
    return ResponseEntity.ok(conteudoEducativoService.listarDisponiveis());
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<List<ConteudoEducativoResponse>> listarTodos() {
    return ResponseEntity.ok(conteudoEducativoService.listarTodos());
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ConteudoEducativoResponse> buscarPorId(@PathVariable Integer id) {
    return ResponseEntity.ok(conteudoEducativoService.buscarPorId(id));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ConteudoEducativoResponse> criar(
      @Valid @RequestBody CriarConteudoEducativoRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(conteudoEducativoService.criar(request));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ConteudoEducativoResponse> atualizar(
      @PathVariable Integer id, @Valid @RequestBody AtualizarConteudoEducativoRequest request) {
    return ResponseEntity.ok(conteudoEducativoService.atualizar(id, request));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ConteudoEducativoResponse> atualizarParcial(
      @PathVariable Integer id,
      @Valid @RequestBody AtualizarConteudoEducativoParcialRequest request) {
    return ResponseEntity.ok(conteudoEducativoService.atualizarParcial(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> excluir(@PathVariable Integer id) {
    conteudoEducativoService.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
