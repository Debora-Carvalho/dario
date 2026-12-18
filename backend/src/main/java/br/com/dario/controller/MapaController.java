package br.com.dario.controller;

import br.com.dario.dto.mapa.LocalMapaResponse;
import br.com.dario.service.MapaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/mapa")
@Validated
@Tag(name = "Mapa", description = "Consulta de locais próximos ao usuário.")
public class MapaController {

  private final MapaService mapaService;

  public MapaController(MapaService mapaService) {
    this.mapaService = mapaService;
  }

  @GetMapping("/locais")
  @PreAuthorize("@authorizationService.isOwnerOrAdmin(#p0, authentication)")
  @Operation(
      summary = "Buscar locais próximos",
      description =
          "Busca estabelecimentos e espaços de saúde e bem-estar próximos às coordenadas cadastradas do usuário.")
  public ResponseEntity<List<LocalMapaResponse>> buscarLocaisProximos(
      @Parameter(description = "Identificador UUID do usuário.") @PathVariable UUID usuarioId,
      @Parameter(
              description = "Raio de busca em quilômetros. Valor permitido entre 1 e 20.",
              example = "5")
          @RequestParam(defaultValue = "5")
          @Min(1)
          @Max(20)
          int raioKm) {

    List<LocalMapaResponse> locais = mapaService.buscarLocaisProximos(usuarioId, raioKm);

    return ResponseEntity.ok(locais);
  }
}
