package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.dario.dto.missao.AtualizarMissaoParcialRequest;
import br.com.dario.dto.missao.AtualizarMissaoRequest;
import br.com.dario.dto.missao.CriarMissaoRequest;
import br.com.dario.dto.missao.MissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Missao;
import br.com.dario.model.Usuario;
import br.com.dario.repository.MissaoRepository;
import br.com.dario.repository.UsuarioRepository;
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
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class MissaoServiceTest {

  @Mock private MissaoRepository missaoRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @InjectMocks private MissaoService missaoService;

  private UUID usuarioId;
  private UUID outroUsuarioId;
  private Usuario usuario;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();
    outroUsuarioId = UUID.randomUUID();

    usuario = new Usuario("Usuário Teste", "teste@dario.com", "senha", LocalDate.of(2000, 1, 1));

    usuario.setId(usuarioId);
  }

  private Missao criarMissao() {
    Missao missao =
        new Missao(
            "Caminhada diária",
            "Faça uma caminhada de pelo menos 20 minutos.",
            CategoriaMissao.EXERCICIO,
            50);

    missao.setId(1);

    return missao;
  }

  private CriarMissaoRequest criarRequest() {
    return new CriarMissaoRequest(
        "Caminhada diária",
        "Faça uma caminhada de pelo menos 20 minutos.",
        CategoriaMissao.EXERCICIO,
        50,
        true);
  }

  @Test
  void deveCriarMissaoPessoal() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.criar(criarRequest(), usuarioId, false);

    assertNotNull(response);
    assertEquals("Caminhada diária", response.titulo());
    assertEquals(CategoriaMissao.EXERCICIO, response.categoria());
    assertEquals(50, response.xp());
    assertTrue(response.disponivel());

    verify(usuarioRepository).findById(usuarioId);
    verify(missaoRepository).save(argThat(m -> m.getUsuario().getId().equals(usuarioId)));
  }

  @Test
  void deveCriarMissaoOficialPorAdministrador() {
    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.criar(criarRequest(), usuarioId, true);

    assertNotNull(response);
    assertEquals("Caminhada diária", response.titulo());

    verify(missaoRepository).save(argThat(m -> m.getUsuario() == null));
    verifyNoInteractions(usuarioRepository);
  }

  @Test
  void naoDeveCriarMissaoPessoalQuandoUsuarioNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> missaoService.criar(criarRequest(), usuarioId, false));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void deveListarMissoesVisiveisAoUsuario() {
    Missao missao = criarMissao();

    when(missaoRepository.buscarVisiveisParaUsuario(usuarioId)).thenReturn(List.of(missao));

    List<MissaoResponse> response = missaoService.listarTodas(usuarioId, false);

    assertEquals(1, response.size());
    assertEquals("Caminhada diária", response.get(0).titulo());

    verify(missaoRepository).buscarVisiveisParaUsuario(usuarioId);
    verify(missaoRepository, never()).findAll();
  }

  @Test
  void deveListarTodasAsMissoesParaAdministrador() {
    Missao missao = criarMissao();

    when(missaoRepository.findAll()).thenReturn(List.of(missao));

    List<MissaoResponse> response = missaoService.listarTodas(usuarioId, true);

    assertEquals(1, response.size());
    assertEquals("Caminhada diária", response.get(0).titulo());

    verify(missaoRepository).findAll();
    verify(missaoRepository, never()).buscarVisiveisParaUsuario(any());
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoExistiremMissoesVisiveis() {
    when(missaoRepository.buscarVisiveisParaUsuario(usuarioId)).thenReturn(List.of());

    List<MissaoResponse> response = missaoService.listarTodas(usuarioId, false);

    assertTrue(response.isEmpty());

    verify(missaoRepository).buscarVisiveisParaUsuario(usuarioId);
  }

  @Test
  void deveBuscarMissaoPorId() {
    Missao missao = criarMissao();

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    MissaoResponse response = missaoService.buscarPorId(1, usuarioId, false);

    assertNotNull(response);
    assertEquals(1, response.id());
    assertEquals("Caminhada diária", response.titulo());

    verify(missaoRepository).findById(1);
  }

  @Test
  void naoDevePermitirBuscarMissaoDeOutroUsuario() {
    Missao missao = criarMissao();

    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(2000, 1, 1));

    outroUsuario.setId(outroUsuarioId);
    missao.setUsuario(outroUsuario);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    assertThrows(AccessDeniedException.class, () -> missaoService.buscarPorId(1, usuarioId, false));
  }

  @Test
  void devePermitirBuscarMissaoOficial() {
    Missao missao = criarMissao();

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    MissaoResponse response = missaoService.buscarPorId(1, usuarioId, false);

    assertNotNull(response);
    assertEquals(1, response.id());
  }

  @Test
  void deveAtualizarMissaoPropria() {
    Missao missao = criarMissao();
    missao.setUsuario(usuario);

    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Corrida diária",
            "Faça uma corrida de pelo menos 30 minutos.",
            CategoriaMissao.EXERCICIO,
            80,
            true);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.atualizar(1, request, usuarioId, false);

    assertEquals("Corrida diária", response.titulo());
    assertEquals("Faça uma corrida de pelo menos 30 minutos.", response.descricao());
    assertEquals(80, response.xp());
    assertTrue(response.disponivel());

    verify(missaoRepository).save(missao);
  }

  @Test
  void naoDevePermitirAtualizarMissaoDeOutroUsuario() {
    Missao missao = criarMissao();

    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(2000, 1, 1));

    outroUsuario.setId(outroUsuarioId);
    missao.setUsuario(outroUsuario);

    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Nova missão", "Nova descrição.", CategoriaMissao.EXERCICIO, 80, true);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    assertThrows(
        AccessDeniedException.class, () -> missaoService.atualizar(1, request, usuarioId, false));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void naoDevePermitirAtualizarMissaoOficialPorUsuarioComum() {
    Missao missao = criarMissao();

    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Nova missão", "Nova descrição.", CategoriaMissao.EXERCICIO, 80, true);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    assertThrows(
        AccessDeniedException.class, () -> missaoService.atualizar(1, request, usuarioId, false));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void devePermitirAdministradorAtualizarMissaoDeOutroUsuario() {
    Missao missao = criarMissao();

    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(2000, 1, 1));

    outroUsuario.setId(outroUsuarioId);
    missao.setUsuario(outroUsuario);

    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Nova missão", "Nova descrição.", CategoriaMissao.EXERCICIO, 80, true);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.atualizar(1, request, usuarioId, true);

    assertEquals("Nova missão", response.titulo());

    verify(missaoRepository).save(missao);
  }

  @Test
  void deveAtualizarMissaoParcialmente() {
    Missao missao = criarMissao();
    missao.setUsuario(usuario);

    AtualizarMissaoParcialRequest request = new AtualizarMissaoParcialRequest();
    request.setTitulo("Caminhada de 30 minutos");

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.atualizarParcial(1, request, usuarioId, false);

    assertEquals("Caminhada de 30 minutos", response.titulo());
    assertEquals(missao.getDescricao(), response.descricao());
    assertEquals(CategoriaMissao.EXERCICIO, response.categoria());
    assertEquals(50, response.xp());

    verify(missaoRepository).save(missao);
  }

  @Test
  void deveDesativarMissaoPropriaLogicamente() {
    Missao missao = criarMissao();
    missao.setUsuario(usuario);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    missaoService.excluir(1, usuarioId, false);

    assertFalse(missao.getDisponivel());

    verify(missaoRepository).save(missao);
  }

  @Test
  void naoDevePermitirDesativarMissaoDeOutroUsuario() {
    Missao missao = criarMissao();

    Usuario outroUsuario =
        new Usuario("Outro Usuário", "outro@dario.com", "senha", LocalDate.of(2000, 1, 1));

    outroUsuario.setId(outroUsuarioId);
    missao.setUsuario(outroUsuario);

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    assertThrows(AccessDeniedException.class, () -> missaoService.excluir(1, usuarioId, false));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void naoDeveAtualizarMissaoInexistente() {
    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Nova missão", "Descrição da missão.", CategoriaMissao.AUTOCUIDADO, 30, true);

    when(missaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> missaoService.atualizar(99, request, usuarioId, true));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void naoDeveDesativarMissaoInexistente() {
    when(missaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> missaoService.excluir(99, usuarioId, true));

    verify(missaoRepository, never()).save(any(Missao.class));
  }
}
