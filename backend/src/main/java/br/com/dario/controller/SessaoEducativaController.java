
package br.com.dario.controller;

import br.com.dario.dto.educacao.resposta.RegistrarRespostaEducativaRequest;
import br.com.dario.dto.educacao.resposta.RespostaEducativaResponse;
import br.com.dario.dto.educacao.sessao.IniciarSessaoEducativaRequest;
import br.com.dario.dto.educacao.sessao.SessaoEducativaResponse;
import br.com.dario.service.SessaoEducativaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
    name = "Sessões Educativas",
    description = "Gerenciamento de sessões de aprendizagem do DARIO Responde.")
public class SessaoEducativaController {

  private final SessaoEducativaService sessaoEducativaService;

  @PostMapping
  @Operation(
      summary = "Iniciar sessão educativa",
      description =
          "Inicia uma sessão educativa para o usuário autenticado, a partir de um conteúdo "
              + "educativo disponível.")
  public ResponseEntity<SessaoEducativaResponse> iniciar(
      @Valid @RequestBody IniciarSessaoEducativaRequest request,
      Authentication authentication) {

    SessaoEducativaResponse response = sessaoEducativaService.iniciar(request, authentication);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @Operation(
      summary = "Listar minhas sessões",
      description =
          "Retorna todas as sessões educativas pertencentes ao usuário autenticado.")
  public ResponseEntity<List<SessaoEducativaResponse>> listarMinhasSessoes(
      Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.listarMinhasSessoes(authentication));
  }

  @GetMapping("/{sessaoId}")
  @Operation(
      summary = "Consultar minha sessão",
      description =
          "Retorna os dados de uma sessão educativa específica do usuário autenticado.")
  public ResponseEntity<SessaoEducativaResponse> buscarMinhaSessao(
      @Parameter(description = "Identificador da sessão educativa", example = "1")
          @PathVariable Integer sessaoId,
      Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.buscarMinhaSessao(sessaoId, authentication));
  }

  @PostMapping("/{sessaoId}/respostas")
  @Operation(
      summary = "Registrar resposta educativa",
      description =
          "Registra a alternativa selecionada pelo usuário em uma etapa da sessão educativa "
              + "e retorna o resultado da resposta.")
  public ResponseEntity<RespostaEducativaResponse> registrarResposta(
      @Parameter(description = "Identificador da sessão educativa", example = "1")
          @PathVariable Integer sessaoId,
      @Valid @RequestBody RegistrarRespostaEducativaRequest request,
      Authentication authentication) {

    return ResponseEntity.ok(
        sessaoEducativaService.registrarResposta(sessaoId, request, authentication));
  }

  @PostMapping("/{sessaoId}/avancar")
  @Operation(
      summary = "Avançar sessão educativa",
      description =
          "Avança para a próxima mensagem ou etapa da sessão educativa, conforme o fluxo "
              + "configurado para o conteúdo.")
  public ResponseEntity<SessaoEducativaResponse> avancarMensagem(
      @Parameter(description = "Identificador da sessão educativa", example = "1")
          @PathVariable Integer sessaoId,
      Authentication authentication) {

    return ResponseEntity.ok(sessaoEducativaService.avancarMensagem(sessaoId, authentication));
  }
}
