package br.com.dario.controller;

import br.com.dario.dto.exercicio.AtualizarExercicioParcialRequest;
import br.com.dario.dto.exercicio.AtualizarExercicioRequest;
import br.com.dario.dto.exercicio.CriarExercicioRequest;
import br.com.dario.dto.exercicio.ExercicioResponse;
import br.com.dario.service.ExercicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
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
@RequestMapping("/api/usuarios/{usuarioId}/exercicios")
@Tag(
    name = "Exercícios",
    description = "Gerenciamento de exercícios físicos cadastrados pelos usuários.")
public class ExercicioController {

  private final ExercicioService exercicioService;

  public ExercicioController(ExercicioService exercicioService) {
    this.exercicioService = exercicioService;
  }

  @PostMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Cadastrar exercício",
      description = "Cadastra um novo exercício associado ao usuário informado.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Exercício cadastrado com sucesso."),
    @ApiResponse(responseCode = "400", description = "Dados inválidos."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public ResponseEntity<ExercicioResponse> criar(
      @PathVariable UUID usuarioId, @Valid @RequestBody CriarExercicioRequest request) {

    ExercicioResponse response = exercicioService.criar(usuarioId, request);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Listar exercícios disponíveis",
      description = "Retorna os exercícios públicos e os exercícios próprios do usuário.")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Lista retornada com sucesso.")})
  public ResponseEntity<List<ExercicioResponse>> listarDisponiveis(@PathVariable UUID usuarioId) {

    return ResponseEntity.ok(exercicioService.listarDisponiveis(usuarioId));
  }

  @GetMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p1, authentication)")
  @Operation(
      summary = "Buscar exercício por ID",
      description = "Retorna os detalhes de um exercício público ou pertencente ao usuário.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Exercício encontrado."),
    @ApiResponse(responseCode = "404", description = "Exercício não encontrado.")
  })
  public ResponseEntity<ExercicioResponse> buscarPorId(
      @PathVariable Integer id, @PathVariable UUID usuarioId) {

    return ResponseEntity.ok(exercicioService.buscarPorId(id, usuarioId));
  }

  @PutMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p1, authentication)")
  @Operation(
      summary = "Atualizar exercício",
      description = "Substitui os dados editáveis de um exercício pertencente ao usuário.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Exercício atualizado com sucesso."),
    @ApiResponse(responseCode = "400", description = "Dados inválidos."),
    @ApiResponse(responseCode = "404", description = "Exercício não encontrado.")
  })
  public ResponseEntity<ExercicioResponse> atualizar(
      @PathVariable Integer id,
      @PathVariable UUID usuarioId,
      @Valid @RequestBody AtualizarExercicioRequest request) {

    return ResponseEntity.ok(exercicioService.atualizar(id, usuarioId, request));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p1, authentication)")
  @Operation(
      summary = "Atualizar exercício parcialmente",
      description = "Atualiza somente os campos informados na requisição.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Exercício atualizado com sucesso."),
    @ApiResponse(responseCode = "400", description = "Dados inválidos."),
    @ApiResponse(responseCode = "404", description = "Exercício não encontrado.")
  })
  public ResponseEntity<ExercicioResponse> atualizarParcial(
      @PathVariable Integer id,
      @PathVariable UUID usuarioId,
      @Valid @RequestBody AtualizarExercicioParcialRequest request) {

    return ResponseEntity.ok(exercicioService.atualizarParcial(id, usuarioId, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p1, authentication)")
  @Operation(
      summary = "Desativar exercício",
      description = "Realiza a exclusão lógica do exercício, preservando seu registro no banco.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Exercício desativado com sucesso."),
    @ApiResponse(responseCode = "404", description = "Exercício não encontrado.")
  })
  public ResponseEntity<Void> excluir(@PathVariable Integer id, @PathVariable UUID usuarioId) {

    exercicioService.excluir(id, usuarioId);

    return ResponseEntity.noContent().build();
  }
}
