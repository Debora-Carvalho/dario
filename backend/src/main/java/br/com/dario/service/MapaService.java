package br.com.dario.service;

import br.com.dario.dto.mapa.LocalMapaResponse;
import br.com.dario.model.Usuario;
import br.com.dario.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MapaService {

  private final UsuarioRepository usuarioRepository;
  private final OverpassService overpassService;

  public MapaService(UsuarioRepository usuarioRepository, OverpassService overpassService) {
    this.usuarioRepository = usuarioRepository;
    this.overpassService = overpassService;
  }

  public List<LocalMapaResponse> buscarLocaisProximos(UUID usuarioId, int raioKm) {

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));

    Double latitude = usuario.getLatitude();
    Double longitude = usuario.getLongitude();

    if (latitude == null || longitude == null) {
      throw new ResponseStatusException(
          HttpStatus.UNPROCESSABLE_ENTITY,
          "O usuário não possui coordenadas cadastradas. Atualize o endereço para utilizar o mapa.");
    }

    return overpassService.buscarLocais(latitude, longitude, raioKm);
  }
}
