package br.com.dario.controller;

import br.com.dario.dto.educacao.resposta.RegistrarRespostaEducativaRequest;
import br.com.dario.dto.educacao.resposta.RespostaEducativaResponse;
import br.com.dario.dto.educacao.sessao.IniciarSessaoEducativaRequest;
import br.com.dario.dto.educacao.sessao.SessaoEducativaResponse;
import br.com.dario.service.SessaoEducativaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/educacao/sessoes")
@RequiredArgsConstructor
public class SessaoEducativaController {

  private final SessaoEducativaService sessaoEducativaService;

  @PostMapping
  public ResponseEntity<SessaoEducativaResponse> iniciar(
      @Valid @RequestBody IniciarSessaoEducativaRequest request, Authentication authentication) {

    SessaoEducativaResponse response = sessaoEducativaService.iniciar(request, authentication);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  public ResponseEntity<List<SessaoEducativaResponse>> listarMinhasSessoes(
      Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.listarMinhasSessoes(authentication));
  }

  @GetMapping("/{sessaoId}")
  public ResponseEntity<SessaoEducativaResponse> buscarMinhaSessao(
      @PathVariable Integer sessaoId, Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.buscarMinhaSessao(sessaoId, authentication));
  }

  @PostMapping("/{sessaoId}/respostas")
  public ResponseEntity<RespostaEducativaResponse> registrarResposta(
      @PathVariable Integer sessaoId,
      @Valid @RequestBody RegistrarRespostaEducativaRequest request,
      Authentication authentication) {

    return ResponseEntity.ok(
        sessaoEducativaService.registrarResposta(sessaoId, request, authentication));
  }

  @PostMapping("/{sessaoId}/avancar")
  public ResponseEntity<SessaoEducativaResponse> avancarMensagem(
      @PathVariable Integer sessaoId, Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.avancarMensagem(sessaoId, authentication));
  }
}
