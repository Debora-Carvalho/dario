package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.dario.dto.movimentacaoXP.MovimentacaoXpResponse;
import br.com.dario.dto.movimentacaoXP.ResumoXpResponse;
import br.com.dario.enums.OrigemXp;
import br.com.dario.model.MovimentacaoXp;
import br.com.dario.model.Usuario;
import br.com.dario.repository.MovimentacaoXpRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovimentacaoXpServiceTest {

  @Mock private MovimentacaoXpRepository movimentacaoXpRepository;

  @InjectMocks private MovimentacaoXpService movimentacaoXpService;

  private UUID usuarioId;
  private Usuario usuario;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = new Usuario("Usuário Teste", "teste@dario.com", "senha", LocalDate.of(2000, 1, 1));

    usuario.setId(usuarioId);
  }

  private MovimentacaoXp criarMovimentacao(
      Integer id, OrigemXp origem, Integer referenciaId, Integer xp) {

    MovimentacaoXp movimentacao = new MovimentacaoXp(usuario, origem, referenciaId, xp);

    movimentacao.setId(id);

    return movimentacao;
  }

  @Test
  void deveRegistrarMovimentacaoXp() {
    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.empty());

    when(movimentacaoXpRepository.save(any(MovimentacaoXp.class)))
        .thenAnswer(
            invocation -> {
              MovimentacaoXp movimentacao = invocation.getArgument(0);
              movimentacao.setId(1);
              return movimentacao;
            });

    MovimentacaoXpResponse response =
        movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, 50);

    assertNotNull(response);
    assertEquals(1, response.id());
    assertEquals(OrigemXp.MISSAO, response.origem());
    assertEquals(1, response.referenciaId());
    assertEquals(50, response.xp());
    assertTrue(response.ativo());

    verify(movimentacaoXpRepository).save(any(MovimentacaoXp.class));
  }

  @Test
  void naoDeveDuplicarMovimentacaoExistente() {
    MovimentacaoXp existente = criarMovimentacao(1, OrigemXp.MISSAO, 1, 50);

    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.of(existente));

    MovimentacaoXpResponse response =
        movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, 50);

    assertEquals(1, response.id());
    assertEquals(50, response.xp());
    assertTrue(response.ativo());

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void deveReativarMovimentacaoExistente() {
    MovimentacaoXp existente = criarMovimentacao(1, OrigemXp.MISSAO, 1, 50);
    existente.setAtivo(false);

    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.of(existente));

    when(movimentacaoXpRepository.save(existente)).thenReturn(existente);

    MovimentacaoXpResponse response =
        movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, 50);

    assertTrue(existente.isAtivo());
    assertTrue(response.ativo());
    assertEquals(1, response.id());

    verify(movimentacaoXpRepository).save(existente);
  }

  @Test
  void naoDeveVincularMovimentacaoExistenteAOutroUsuario() {
    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(1999, 1, 1));

    outroUsuario.setId(UUID.randomUUID());

    MovimentacaoXp existente = new MovimentacaoXp(outroUsuario, OrigemXp.MISSAO, 1, 50);

    existente.setId(1);

    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.of(existente));

    assertThrows(
        IllegalStateException.class,
        () -> movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, 50));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void deveDesativarMovimentacaoXp() {
    MovimentacaoXp existente = criarMovimentacao(1, OrigemXp.MISSAO, 1, 50);

    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.of(existente));

    movimentacaoXpService.desativar(usuario, OrigemXp.MISSAO, 1);

    assertFalse(existente.isAtivo());

    verify(movimentacaoXpRepository).save(existente);
  }

  @Test
  void naoDeveDesativarMovimentacaoInexistente() {
    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.empty());

    assertThrows(
        IllegalStateException.class,
        () -> movimentacaoXpService.desativar(usuario, OrigemXp.MISSAO, 1));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void naoDeveDesativarMovimentacaoDeOutroUsuario() {
    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(1999, 1, 1));

    outroUsuario.setId(UUID.randomUUID());

    MovimentacaoXp existente = new MovimentacaoXp(outroUsuario, OrigemXp.MISSAO, 1, 50);

    when(movimentacaoXpRepository.findByOrigemAndReferenciaId(OrigemXp.MISSAO, 1))
        .thenReturn(Optional.of(existente));

    assertThrows(
        IllegalStateException.class,
        () -> movimentacaoXpService.desativar(usuario, OrigemXp.MISSAO, 1));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void naoDeveRegistrarXpComValorInvalido() {
    assertAll(
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, null)),
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, 0)),
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, 1, -10)));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void deveBuscarResumoDeXpDoUsuario() {
    when(movimentacaoXpRepository.somarXpPorUsuario(usuarioId)).thenReturn(250L);

    ResumoXpResponse response = movimentacaoXpService.buscarResumo(usuarioId);

    assertEquals(250L, response.xpTotal());

    verify(movimentacaoXpRepository).somarXpPorUsuario(usuarioId);
  }

  @Test
  void deveBuscarHistoricoDeXpDoUsuario() {
    MovimentacaoXp ativa = criarMovimentacao(2, OrigemXp.MISSAO, 2, 100);
    MovimentacaoXp inativa = criarMovimentacao(1, OrigemXp.EXERCICIO, 1, 50);
    inativa.setAtivo(false);

    List<MovimentacaoXp> movimentacoes = List.of(ativa, inativa);

    when(movimentacaoXpRepository.findByUsuarioIdOrderByDataRegistroDesc(usuarioId))
        .thenReturn(movimentacoes);

    List<MovimentacaoXpResponse> response = movimentacaoXpService.buscarHistorico(usuarioId);

    assertEquals(2, response.size());

    assertEquals(2, response.get(0).id());
    assertEquals(100, response.get(0).xp());
    assertTrue(response.get(0).ativo());

    assertEquals(1, response.get(1).id());
    assertEquals(50, response.get(1).xp());
    assertFalse(response.get(1).ativo());

    verify(movimentacaoXpRepository).findByUsuarioIdOrderByDataRegistroDesc(usuarioId);
  }

  @Test
  void naoDeveRegistrarMovimentacaoComUsuarioInvalido() {
    assertAll(
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(null, OrigemXp.MISSAO, 1, 50)),
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> {
                  Usuario usuarioSemId =
                      new Usuario(
                          "Usuário Teste", "teste@dario.com", "senha", LocalDate.of(2000, 1, 1));

                  movimentacaoXpService.registrar(usuarioSemId, OrigemXp.MISSAO, 1, 50);
                }));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }

  @Test
  void naoDeveRegistrarMovimentacaoSemOrigemOuReferencia() {
    assertAll(
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(usuario, null, 1, 50)),
        () ->
            assertThrows(
                IllegalArgumentException.class,
                () -> movimentacaoXpService.registrar(usuario, OrigemXp.MISSAO, null, 50)));

    verify(movimentacaoXpRepository, never()).save(any(MovimentacaoXp.class));
  }
}
