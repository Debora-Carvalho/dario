package br.com.dario.controller;

import br.com.dario.dto.sentimento.PainelSentimentosResponse;
import br.com.dario.dto.sentimento.RegistrarSentimentoRequest;
import br.com.dario.dto.sentimento.SentimentoResponse;
import br.com.dario.service.UsuarioSentimentoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/sentimentos")
@RequiredArgsConstructor
@Tag(name = "Sentimentos", description = "Registro diário de sentimentos dos usuários.")
public class UsuarioSentimentoController {

  private final UsuarioSentimentoService usuarioSentimentoService;

  @PutMapping("/hoje")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<SentimentoResponse> cadastrarOuAtualizarHoje(
      @PathVariable UUID usuarioId, @Valid @RequestBody RegistrarSentimentoRequest request) {
    return ResponseEntity.ok(usuarioSentimentoService.cadastrarOuAtualizar(usuarioId, request));
  }

  @GetMapping("/hoje")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<SentimentoResponse> buscarHoje(@PathVariable UUID usuarioId) {
    SentimentoResponse response = usuarioSentimentoService.buscarHoje(usuarioId);
    return response == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
  }

  @GetMapping("/painel")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  public ResponseEntity<PainelSentimentosResponse> buscarPainelMensal(
      @PathVariable UUID usuarioId) {
    return ResponseEntity.ok(usuarioSentimentoService.buscarPainelMensal(usuarioId));
  }
}
