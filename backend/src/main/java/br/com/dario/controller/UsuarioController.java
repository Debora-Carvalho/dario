package br.com.dario.controller;

import br.com.dario.dto.usuario.AtualizarUsuarioParcialRequest;
import br.com.dario.dto.usuario.AtualizarUsuarioRequest;
import br.com.dario.dto.usuario.CriarUsuarioRequest;
import br.com.dario.dto.usuario.UsuarioResponse;
import br.com.dario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/usuarios")
@SecurityRequirement(name = "bearerAuth")
@Tag(
    name = "Usuários",
    description = "Operações de cadastro, consulta, atualização e exclusão de usuários.")
public class UsuarioController {

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @PostMapping
  @SecurityRequirements
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "Cadastrar usuário",
      description =
          """
          Cadastra um novo usuário na plataforma.
          O e-mail deve ser único e a senha será armazenada utilizando hash BCrypt.
          Novos usuários são cadastrados como usuários comuns, sem privilégios administrativos.
          """)
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Usuário cadastrado com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            """
                {
                  "id": "550e8400-e29b-41d4-a716-446655440000",
                  "nome": "Maria Silva",
                  "email": "maria@email.com",
                  "dataNascimento": "1998-05-20",
                  "cep": "01001-000",
                  "estado": "SP",
                  "cidade": "São Paulo",
                  "genero": "Feminino",
                  "avatarId": "avatar_01",
                  "isAdmin": false,
                  "criadoEm": "2026-12-17"
                }
                """))),
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos."),
    @ApiResponse(
        responseCode = "409",
        description = "Já existe um usuário cadastrado com esse e-mail.")
  })
  public UsuarioResponse criar(
      @Valid
          @RequestBody
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Dados necessários para cadastrar um usuário.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = CriarUsuarioRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                      {
                        "nome": "Maria Silva",
                        "email": "maria@email.com",
                        "senha": "SenhaSegura123",
                        "dataNascimento": "1998-05-20",
                        "cep": "01001-000",
                        "estado": "SP",
                        "cidade": "São Paulo",
                        "genero": "Feminino",
                        "avatarId": "avatar_01"
                      }
                      """)))
          CriarUsuarioRequest request) {
    return usuarioService.criar(request);
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(
      summary = "Listar usuários",
      description = "Retorna a lista de todos os usuários cadastrados na plataforma.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Lista de usuários retornada com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = UsuarioResponse.class)),
                examples =
                    @ExampleObject(
                        value =
                            """
                [
                  {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "nome": "Maria Silva",
                    "email": "maria@email.com",
                    "dataNascimento": "1998-05-20",
                    "cep": "01001-000",
                    "estado": "SP",
                    "cidade": "São Paulo",
                    "genero": "Feminino",
                    "avatarId": "avatar_01",
                    "isAdmin": false,
                    "criadoEm": "2026-12-17"
                  }
                ]
                """)))
  })
  public List<UsuarioResponse> listarTodos() {
    return usuarioService.listarTodos();
  }

  @GetMapping("/me")
  @Operation(
      summary = "Consultar meu perfil",
      description = "Retorna os dados do usuário autenticado, identificado pelo token JWT.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Perfil retornado com sucesso.",
        content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public UsuarioResponse buscarMeuPerfil(Authentication authentication) {
    UUID usuarioId = UUID.fromString(authentication.getName());
    return usuarioService.buscarPorId(usuarioId);
  }

  @PutMapping("/me")
  @Operation(
      summary = "Atualizar meu perfil",
      description =
          """
          Atualiza todos os campos editáveis do perfil do usuário autenticado.
          Todos os campos obrigatórios devem ser enviados.
          A senha e o nível de acesso administrativo não são alterados por esta operação.
          """)
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Perfil atualizado com sucesso.",
        content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos."),
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado."),
    @ApiResponse(responseCode = "409", description = "O e-mail informado já está cadastrado.")
  })
  public UsuarioResponse atualizarMeuPerfil(
      @Valid @RequestBody AtualizarUsuarioRequest request, Authentication authentication) {
    UUID usuarioId = UUID.fromString(authentication.getName());
    return usuarioService.atualizar(usuarioId, request);
  }

  @PatchMapping("/me")
  @Operation(
      summary = "Atualizar parcialmente meu perfil",
      description =
          """
          Atualiza somente os campos enviados no corpo da requisição.
          Campos omitidos permanecem inalterados.
          Campos opcionais enviados como null terão seus valores removidos.
          A senha e o nível de acesso administrativo não são alterados por esta operação.
          """)
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Perfil atualizado parcialmente com sucesso.",
        content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos."),
    @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado."),
    @ApiResponse(responseCode = "409", description = "O e-mail informado já está cadastrado.")
  })
  public UsuarioResponse atualizarMeuPerfilParcial(
      @Valid @RequestBody AtualizarUsuarioParcialRequest request, Authentication authentication) {
    UUID usuarioId = UUID.fromString(authentication.getName());
    return usuarioService.atualizarParcial(usuarioId, request);
  }

  @GetMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Buscar usuário por ID",
      description = "Localiza um usuário pelo seu identificador UUID.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Usuário encontrado.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class))),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public UsuarioResponse buscarPorId(
      @Parameter(
              description = "UUID do usuário que será consultado.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID id) {
    return usuarioService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Atualizar usuário",
      description =
          """
          Atualiza os dados cadastrais de um usuário existente.
          Todos os campos editáveis devem ser enviados.
          A senha e o nível de acesso administrativo não são alterados por esta operação.
          """)
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Usuário atualizado com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class))),
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado."),
    @ApiResponse(responseCode = "409", description = "O e-mail informado já está cadastrado.")
  })
  public UsuarioResponse atualizar(
      @Parameter(
              description = "UUID do usuário que será atualizado.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID id,
      @Valid
          @RequestBody
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Novos dados cadastrais do usuário.",
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = AtualizarUsuarioRequest.class),
                      examples =
                          @ExampleObject(
                              value =
                                  """
                      {
                        "nome": "Maria Silva Santos",
                        "email": "maria.santos@email.com",
                        "dataNascimento": "1998-05-20",
                        "cep": "01001-000",
                        "estado": "SP",
                        "cidade": "São Paulo",
                        "genero": "Feminino",
                        "avatarId": "avatar_02"
                      }
                      """)))
          AtualizarUsuarioRequest request) {
    return usuarioService.atualizar(id, request);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Atualizar parcialmente usuário",
      description =
          """
          Atualiza parcialmente os dados cadastrais de um usuário existente.
          Somente os campos enviados serão modificados.
          Campos opcionais enviados como null terão seus valores removidos.
          Campos omitidos permanecerão inalterados.
          A senha e o nível de acesso administrativo não são alterados por esta operação.
          """)
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Usuário atualizado parcialmente com sucesso.",
        content =
            @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UsuarioResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            """
                {
                  "id": "550e8400-e29b-41d4-a716-446655440000",
                  "nome": "Maria Silva",
                  "email": "maria@email.com",
                  "dataNascimento": "1998-05-20",
                  "cep": "01001-000",
                  "estado": "SP",
                  "cidade": "Santos",
                  "genero": "Feminino",
                  "avatarId": "avatar_01",
                  "isAdmin": false,
                  "criadoEm": "2026-12-17"
                }
                """))),
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado."),
    @ApiResponse(responseCode = "409", description = "O e-mail informado já está cadastrado.")
  })
  public UsuarioResponse atualizarParcial(
      @Parameter(
              description = "UUID do usuário que será atualizado.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID id,
      @Valid
          @RequestBody
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  """
                  Informe somente os campos que deseja modificar.
                  Campos omitidos não serão alterados.
                  Campos opcionais enviados como null serão removidos.
                  """,
              required = true,
              content =
                  @Content(
                      schema = @Schema(implementation = AtualizarUsuarioParcialRequest.class),
                      examples = {
                        @ExampleObject(
                            name = "Atualizar cidade",
                            summary = "Modifica somente a cidade",
                            value =
                                """
                            {
                              "cidade": "Santos"
                            }
                            """),
                        @ExampleObject(
                            name = "Atualizar nome e e-mail",
                            summary = "Modifica dois campos",
                            value =
                                """
                            {
                              "nome": "Maria Silva Santos",
                              "email": "maria.santos@email.com"
                            }
                            """),
                        @ExampleObject(
                            name = "Remover CEP",
                            summary = "Limpa um campo opcional",
                            value =
                                """
                            {
                              "cep": null
                            }
                            """)
                      }))
          AtualizarUsuarioParcialRequest request) {
    return usuarioService.atualizarParcial(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Excluir usuário",
      description = "Remove permanentemente o cadastro de um usuário pelo seu UUID.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "204",
        description = "Usuário excluído com sucesso. Nenhum conteúdo será retornado."),
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.")
  })
  public void excluir(
      @Parameter(
              description = "UUID do usuário que será excluído.",
              example = "550e8400-e29b-41d4-a716-446655440000",
              required = true)
          @PathVariable
          UUID id) {
    usuarioService.excluir(id);
  }
}
