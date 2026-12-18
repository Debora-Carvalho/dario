package br.com.dario.controller;

import br.com.dario.dto.meditacao.AtualizarMeditacaoParcialRequest;
import br.com.dario.dto.meditacao.AtualizarMeditacaoRequest;
import br.com.dario.dto.meditacao.CriarMeditacaoRequest;
import br.com.dario.dto.meditacao.MeditacaoResponse;
import br.com.dario.service.MeditacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meditacoes")
@Tag(name = "Meditações", description = "Gerenciamento do catálogo de meditações guiadas.")
public class MeditacaoController {

  private final MeditacaoService meditacaoService;

  public MeditacaoController(MeditacaoService meditacaoService) {
    this.meditacaoService = meditacaoService;
  }

  @PostMapping
  @Operation(
      summary = "Cadastrar meditação",
      description = "Cadastra uma nova meditação no catálogo da plataforma.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Meditação cadastrada com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = MeditacaoResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            """
                                {
                                  "id": 5,
                                  "titulo": "Meditação para dormir",
                                  "descricao": "Uma prática para relaxar antes de dormir.",
                                  "duracaoMinutos": 8,
                                  "instrucao": "Respire profundamente e relaxe.",
                                  "ativa": true
                                }
                                """))),
    @ApiResponse(responseCode = "400", description = "Dados inválidos.")
  })
  public ResponseEntity<MeditacaoResponse> criar(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Dados da meditação.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = CriarMeditacaoRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                    {
                                      "titulo": "Meditação para dormir",
                                      "descricao": "Uma prática para relaxar antes de dormir.",
                                      "duracaoMinutos": 8,
                                      "instrucao": "Respire profundamente e relaxe.",
                                      "ativa": true
                                    }
                                    """)))
          @Valid
          @RequestBody
          CriarMeditacaoRequest request) {

    MeditacaoResponse response = meditacaoService.criar(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @Operation(
      summary = "Listar todas as meditações",
      description = "Retorna todas as meditações cadastradas, incluindo as inativas.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Lista de meditações retornada.",
        content =
            @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = MeditacaoResponse.class))))
  })
  public ResponseEntity<List<MeditacaoResponse>> listarTodas() {
    return ResponseEntity.ok(meditacaoService.listarTodas());
  }

  @GetMapping("/ativas")
  @Operation(
      summary = "Listar meditações ativas",
      description = "Retorna somente as meditações disponíveis para realização.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Lista de meditações ativas retornada.",
        content =
            @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = MeditacaoResponse.class))))
  })
  public ResponseEntity<List<MeditacaoResponse>> listarAtivas() {
    return ResponseEntity.ok(meditacaoService.listarAtivas());
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Buscar meditação por ID",
      description = "Retorna os dados de uma meditação específica.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Meditação encontrada.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = MeditacaoResponse.class))),
    @ApiResponse(responseCode = "404", description = "Meditação não encontrada.")
  })
  public ResponseEntity<MeditacaoResponse> buscarPorId(
      @Parameter(description = "ID da meditação.", example = "1", required = true) @PathVariable
          Integer id) {

    return ResponseEntity.ok(meditacaoService.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Atualizar meditação",
      description = "Substitui todos os campos editáveis de uma meditação.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Meditação atualizada.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = MeditacaoResponse.class))),
    @ApiResponse(responseCode = "400", description = "Dados inválidos."),
    @ApiResponse(responseCode = "404", description = "Meditação não encontrada.")
  })
  public ResponseEntity<MeditacaoResponse> atualizar(
      @Parameter(description = "ID da meditação.", example = "1", required = true) @PathVariable
          Integer id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Todos os campos editáveis da meditação.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = AtualizarMeditacaoRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                    {
                                      "titulo": "Respire e relaxe",
                                      "descricao": "Uma prática para aliviar a tensão.",
                                      "duracaoMinutos": 4,
                                      "instrucao": "Inspire e expire lentamente.",
                                      "ativa": true
                                    }
                                    """)))
          @Valid
          @RequestBody
          AtualizarMeditacaoRequest request) {

    return ResponseEntity.ok(meditacaoService.atualizar(id, request));
  }

  @PatchMapping("/{id}")
  @Operation(
      summary = "Atualizar parcialmente uma meditação",
      description = "Altera somente os campos informados na requisição.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Meditação atualizada parcialmente.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = MeditacaoResponse.class))),
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou nenhum campo informado."),
    @ApiResponse(responseCode = "404", description = "Meditação não encontrada.")
  })
  public ResponseEntity<MeditacaoResponse> atualizarParcial(
      @Parameter(description = "ID da meditação.", example = "1", required = true) @PathVariable
          Integer id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Informe somente os campos que deseja alterar.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = AtualizarMeditacaoParcialRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                    {
                                      "duracaoMinutos": 6,
                                      "ativa": true
                                    }
                                    """)))
          @Valid
          @RequestBody
          AtualizarMeditacaoParcialRequest request) {

    return ResponseEntity.ok(meditacaoService.atualizarParcial(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(
      summary = "Desativar meditação",
      description = "Realiza a exclusão lógica, mantendo o registro e o histórico de realizações.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Meditação desativada."),
    @ApiResponse(responseCode = "404", description = "Meditação não encontrada.")
  })
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public ResponseEntity<Void> excluir(
      @Parameter(description = "ID da meditação.", example = "1", required = true) @PathVariable
          Integer id) {

    meditacaoService.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
