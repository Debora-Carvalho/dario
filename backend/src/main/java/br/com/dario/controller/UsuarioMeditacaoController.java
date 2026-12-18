package br.com.dario.controller;

import br.com.dario.dto.usuarioMeditacao.RegistrarMeditacaoRequest;
import br.com.dario.dto.usuarioMeditacao.UsuarioMeditacaoResponse;
import br.com.dario.service.UsuarioMeditacaoService;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/meditacoes")
@Tag(
    name = "Histórico de Meditações",
    description = "Registro e consulta das meditações realizadas pelos usuários.")
public class UsuarioMeditacaoController {

  private final UsuarioMeditacaoService usuarioMeditacaoService;

  public UsuarioMeditacaoController(UsuarioMeditacaoService usuarioMeditacaoService) {
    this.usuarioMeditacaoService = usuarioMeditacaoService;
  }

  @PostMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Registrar meditação realizada",
      description =
          "Registra a conclusão de uma meditação pelo usuário. "
              + "Cada requisição gera um novo registro, permitindo repetições no mesmo dia.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Realização registrada com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioMeditacaoResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            """
                            {
                              "id": 1,
                              "meditacaoId": 2,
                              "titulo": "Comece bem o dia",
                              "duracaoMinutos": 5,
                              "dataRealizacao": "2026-12-18"
                            }
                            """))),
    @ApiResponse(
        responseCode = "400",
        description = "ID da meditação inválido ou meditação inativa."),
    @ApiResponse(responseCode = "404", description = "Usuário ou meditação não encontrados.")
  })
  public ResponseEntity<UsuarioMeditacaoResponse> registrar(
      @Parameter(
              description = "UUID do usuário que realizou a meditação.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID usuarioId,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Identificador da meditação concluída.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = RegistrarMeditacaoRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                  {
                                    "meditacaoId": 2
                                  }
                                  """)))
          @Valid
          @RequestBody
          RegistrarMeditacaoRequest request) {

    UsuarioMeditacaoResponse response =
        usuarioMeditacaoService.registrar(usuarioId, request.getMeditacaoId());

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar histórico de meditações",
      description = "Retorna todas as meditações realizadas pelo usuário.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Histórico retornado com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                array =
                    @ArraySchema(
                        schema = @Schema(implementation = UsuarioMeditacaoResponse.class)))),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public ResponseEntity<List<UsuarioMeditacaoResponse>> listarHistorico(
      @Parameter(
              description = "UUID do usuário.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID usuarioId) {

    return ResponseEntity.ok(usuarioMeditacaoService.listarHistorico(usuarioId));
  }

  @GetMapping("/data/{data}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar meditações por data",
      description = "Retorna todas as realizações do usuário em uma data específica.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Realizações da data retornadas.",
        content =
            @Content(
                mediaType = "application/json",
                array =
                    @ArraySchema(
                        schema = @Schema(implementation = UsuarioMeditacaoResponse.class)))),
    @ApiResponse(responseCode = "400", description = "Data inválida."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public ResponseEntity<List<UsuarioMeditacaoResponse>> listarPorData(
      @Parameter(
              description = "UUID do usuário.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID usuarioId,
      @Parameter(
              description = "Data da realização no formato AAAA-MM-DD.",
              example = "2026-12-18",
              required = true)
          @PathVariable
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate data) {

    return ResponseEntity.ok(usuarioMeditacaoService.listarPorData(usuarioId, data));
  }

  @GetMapping("/periodo")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Consultar meditações por período",
      description =
          "Retorna as realizações do usuário dentro de um intervalo de datas, incluindo os extremos.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Realizações do período retornadas.",
        content =
            @Content(
                mediaType = "application/json",
                array =
                    @ArraySchema(
                        schema = @Schema(implementation = UsuarioMeditacaoResponse.class)))),
    @ApiResponse(responseCode = "400", description = "Período inválido."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public ResponseEntity<List<UsuarioMeditacaoResponse>> listarPorPeriodo(
      @Parameter(
              description = "UUID do usuário.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID usuarioId,
      @Parameter(
              description = "Data inicial no formato AAAA-MM-DD.",
              example = "2026-12-01",
              required = true)
          @RequestParam
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @Parameter(
              description = "Data final no formato AAAA-MM-DD.",
              example = "2026-12-31",
              required = true)
          @RequestParam
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fim) {

    return ResponseEntity.ok(usuarioMeditacaoService.listarPorPeriodo(usuarioId, inicio, fim));
  }

  @GetMapping("/total")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Contar meditações realizadas",
      description = "Retorna a quantidade total de sessões concluídas pelo usuário.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Quantidade retornada.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(type = "integer", format = "int64", example = "25"))),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public ResponseEntity<Long> contarRealizacoes(
      @Parameter(
              description = "UUID do usuário.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID usuarioId) {

    return ResponseEntity.ok(usuarioMeditacaoService.contarRealizacoes(usuarioId));
  }
}
