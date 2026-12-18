package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.dario.dto.mapa.LocalMapaResponse;
import br.com.dario.model.Usuario;
import br.com.dario.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MapaServiceTest {

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private OverpassService overpassService;

  @InjectMocks private MapaService mapaService;

  private UUID usuarioId;
  private Usuario usuario;

  @BeforeEach
  void configurar() {
    usuarioId = UUID.randomUUID();

    usuario =
        new Usuario(
            "Maria Silva",
            "maria@email.com",
            "senhaCriptografada",
            java.time.LocalDate.of(1998, 5, 20));

    usuario.setLatitude(-23.5505);
    usuario.setLongitude(-46.6333);
  }

  @Test
  void deveBuscarLocaisProximosComCoordenadasDoUsuario() {
    LocalMapaResponse local =
        new LocalMapaResponse(
            "node/123",
            "Unidade de Saúde",
            "health",
            "clinic",
            -23.5510,
            -46.6340,
            "Rua Exemplo, 100",
            "");

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(overpassService.buscarLocais(-23.5505, -46.6333, 5)).thenReturn(List.of(local));

    List<LocalMapaResponse> resultado = mapaService.buscarLocaisProximos(usuarioId, 5);

    assertEquals(1, resultado.size());
    assertEquals("Unidade de Saúde", resultado.get(0).nome());
    assertEquals("health", resultado.get(0).categoria());

    verify(usuarioRepository).findById(usuarioId);
    verify(overpassService).buscarLocais(-23.5505, -46.6333, 5);
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoExistiremLocais() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(overpassService.buscarLocais(-23.5505, -46.6333, 5)).thenReturn(List.of());

    List<LocalMapaResponse> resultado = mapaService.buscarLocaisProximos(usuarioId, 5);

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());

    verify(overpassService).buscarLocais(-23.5505, -46.6333, 5);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    ResponseStatusException exception =
        assertThrows(
            ResponseStatusException.class, () -> mapaService.buscarLocaisProximos(usuarioId, 5));

    assertEquals(404, exception.getStatusCode().value());

    verifyNoInteractions(overpassService);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoPossuirLatitude() {
    usuario.setLatitude(null);

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    ResponseStatusException exception =
        assertThrows(
            ResponseStatusException.class, () -> mapaService.buscarLocaisProximos(usuarioId, 5));

    assertEquals(422, exception.getStatusCode().value());

    verifyNoInteractions(overpassService);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoPossuirLongitude() {
    usuario.setLongitude(null);

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    ResponseStatusException exception =
        assertThrows(
            ResponseStatusException.class, () -> mapaService.buscarLocaisProximos(usuarioId, 5));

    assertEquals(422, exception.getStatusCode().value());

    verifyNoInteractions(overpassService);
  }

  @Test
  void deveRepassarRaioInformadoParaOverpass() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(overpassService.buscarLocais(-23.5505, -46.6333, 10)).thenReturn(List.of());

    mapaService.buscarLocaisProximos(usuarioId, 10);

    verify(overpassService).buscarLocais(-23.5505, -46.6333, 10);
  }

  @Test
  void devePropagarErroDaConsultaOverpass() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(overpassService.buscarLocais(-23.5505, -46.6333, 5))
        .thenThrow(new RuntimeException("Falha na API Overpass"));

    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> mapaService.buscarLocaisProximos(usuarioId, 5));

    assertEquals("Falha na API Overpass", exception.getMessage());
  }
}
