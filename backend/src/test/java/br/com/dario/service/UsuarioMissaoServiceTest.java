package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import br.com.dario.dto.missao.AtualizarStatusMissaoRequest;
import br.com.dario.dto.missao.UsuarioMissaoResponse;
import br.com.dario.enums.CategoriaMissao;
import br.com.dario.enums.OrigemXp;
import br.com.dario.enums.StatusMissao;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Missao;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioMissao;
import br.com.dario.repository.MissaoRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioMissaoServiceTest {

  @Mock private UsuarioMissaoRepository usuarioMissaoRepository;

  @Mock private MissaoRepository missaoRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private MovimentacaoXpService movimentacaoXpService;

  @Mock private UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  @InjectMocks private UsuarioMissaoService usuarioMissaoService;

  private UUID usuarioId;
  private Usuario usuario;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = new Usuario("Usuário Teste", "teste@dario.com", "senha", LocalDate.of(2000, 1, 1));

    usuario.setId(usuarioId);
  }

  private Missao criarMissao(Integer id, CategoriaMissao categoria) {
    Missao missao = new Missao("Missão " + categoria, "Descrição da missão.", categoria, 50);

    missao.setId(id);

    return missao;
  }

  private UsuarioMissao criarAtribuicao(Integer id, Missao missao, StatusMissao status) {
    UsuarioMissao atribuicao = new UsuarioMissao(usuario, missao);

    atribuicao.setId(id);
    atribuicao.setDataAtribuicao(LocalDate.now());
    atribuicao.setStatus(status);

    return atribuicao;
  }

  @Test
  void deveAtribuirQuatroMissoesUmaDeCadaCategoria() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(usuarioMissaoRepository.findByUsuarioIdAndDataAtribuicao(usuarioId, LocalDate.now()))
        .thenReturn(new ArrayList<>());

    int id = 1;

    for (CategoriaMissao categoria : CategoriaMissao.values()) {
      when(missaoRepository.buscarDisponiveisPorCategoriaEUsuario(categoria, usuarioId))
          .thenReturn(List.of(criarMissao(id++, categoria)));
    }

    when(usuarioMissaoRepository.saveAll(anyList()))
        .thenAnswer(
            invocation -> {
              List<UsuarioMissao> missoes = invocation.getArgument(0);

              missoes.forEach(
                  missao -> {
                    if (missao.getDataAtribuicao() == null) {
                      missao.setDataAtribuicao(LocalDate.now());
                    }

                    if (missao.getStatus() == null) {
                      missao.setStatus(StatusMissao.PENDENTE);
                    }
                  });

              return missoes;
            });

    List<UsuarioMissaoResponse> response = usuarioMissaoService.buscarMissoesDoDia(usuarioId);

    assertEquals(4, response.size());

    Set<CategoriaMissao> categorias = EnumSet.noneOf(CategoriaMissao.class);

    for (UsuarioMissaoResponse missao : response) {
      categorias.add(missao.categoria());
      assertEquals(StatusMissao.PENDENTE, missao.status());
      assertEquals(LocalDate.now(), missao.dataAtribuicao());
    }

    assertEquals(4, categorias.size());

    for (CategoriaMissao categoria : CategoriaMissao.values()) {
      verify(missaoRepository).buscarDisponiveisPorCategoriaEUsuario(categoria, usuarioId);
    }

    verify(usuarioMissaoRepository).saveAll(anyList());
    verifyNoInteractions(usuarioDiaAtividadeService);
  }

  @Test
  void naoDeveDuplicarMissoesJaAtribuidasNoDia() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    List<UsuarioMissao> atribuicoesExistentes = new ArrayList<>();

    int id = 1;

    for (CategoriaMissao categoria : CategoriaMissao.values()) {
      atribuicoesExistentes.add(
          criarAtribuicao(id, criarMissao(id++, categoria), StatusMissao.PENDENTE));
    }

    when(usuarioMissaoRepository.findByUsuarioIdAndDataAtribuicao(usuarioId, LocalDate.now()))
        .thenReturn(atribuicoesExistentes);

    List<UsuarioMissaoResponse> response = usuarioMissaoService.buscarMissoesDoDia(usuarioId);

    assertEquals(4, response.size());

    verify(missaoRepository, never()).buscarDisponiveisPorCategoriaEUsuario(any(), any());
    verify(usuarioMissaoRepository, never()).saveAll(anyList());
    verifyNoInteractions(usuarioDiaAtividadeService);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> usuarioMissaoService.buscarMissoesDoDia(usuarioId));

    verify(usuarioMissaoRepository, never()).findByUsuarioIdAndDataAtribuicao(any(), any());
    verifyNoInteractions(usuarioDiaAtividadeService);
  }

  @Test
  void deveLancarExcecaoQuandoCategoriaNaoPossuirMissoesDisponiveis() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

    when(usuarioMissaoRepository.findByUsuarioIdAndDataAtribuicao(usuarioId, LocalDate.now()))
        .thenReturn(new ArrayList<>());

    when(missaoRepository.buscarDisponiveisPorCategoriaEUsuario(
            CategoriaMissao.EXERCICIO, usuarioId))
        .thenReturn(List.of());

    assertThrows(
        IllegalStateException.class, () -> usuarioMissaoService.buscarMissoesDoDia(usuarioId));

    verify(usuarioMissaoRepository, never()).saveAll(anyList());
    verifyNoInteractions(usuarioDiaAtividadeService);
  }

  @Test
  void deveAtualizarStatusDaMissaoConcederXpERegistrarDiaAtivo() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.PENDENTE);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.CONCLUIDA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    when(usuarioMissaoRepository.save(any(UsuarioMissao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.CONCLUIDA, response.status());
    assertEquals(1, response.id());

    verify(usuarioMissaoRepository).save(atribuicao);
    verify(movimentacaoXpService).registrar(usuario, OrigemXp.MISSAO, 1, 50);
    verify(usuarioDiaAtividadeService).registrarDiaAtivo(usuarioId);
    verify(movimentacaoXpService, never()).desativar(any(), any(), any());
  }

  @Test
  void naoDeveConcederXpQuandoMissaoForIgnorada() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.PENDENTE);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.IGNORADA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    when(usuarioMissaoRepository.save(any(UsuarioMissao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.IGNORADA, response.status());

    verify(usuarioMissaoRepository).save(atribuicao);
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }

  @Test
  void naoDeveConcederXpQuandoMissaoForParcialmenteRealizada() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.PENDENTE);

    AtualizarStatusMissaoRequest request =
        new AtualizarStatusMissaoRequest(StatusMissao.PARCIALMENTE_REALIZADA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    when(usuarioMissaoRepository.save(any(UsuarioMissao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.PARCIALMENTE_REALIZADA, response.status());

    verify(usuarioMissaoRepository).save(atribuicao);
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }

  @Test
  void deveDesmarcarMissaoConcluidaEDesativarXpSemRemoverDiaAtivo() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.CONCLUIDA);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.PENDENTE);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    when(usuarioMissaoRepository.save(any(UsuarioMissao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.PENDENTE, response.status());

    verify(movimentacaoXpService).desativar(usuario, OrigemXp.MISSAO, 1);
    verify(movimentacaoXpService, never()).registrar(any(), any(), any(), any());
    verify(usuarioMissaoRepository).save(atribuicao);
    verifyNoInteractions(usuarioDiaAtividadeService);
  }

  @Test
  void devePermitirConcluirNovamenteMissaoQueFoiDesmarcada() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.PENDENTE);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.CONCLUIDA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    when(usuarioMissaoRepository.save(any(UsuarioMissao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.CONCLUIDA, response.status());

    verify(movimentacaoXpService).registrar(usuario, OrigemXp.MISSAO, 1, 50);
    verify(usuarioDiaAtividadeService).registrarDiaAtivo(usuarioId);
    verify(movimentacaoXpService, never()).desativar(any(), any(), any());
  }

  @Test
  void naoDeveAlterarMissaoConcluidaDiretamenteParaIgnorada() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.CONCLUIDA);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.IGNORADA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    assertThrows(
        IllegalStateException.class,
        () -> usuarioMissaoService.atualizarStatus(usuarioId, 1, request));

    verify(usuarioMissaoRepository, never()).save(any(UsuarioMissao.class));
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }

  @Test
  void naoDeveAlterarMissaoConcluidaDiretamenteParaParcialmenteRealizada() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.CONCLUIDA);

    AtualizarStatusMissaoRequest request =
        new AtualizarStatusMissaoRequest(StatusMissao.PARCIALMENTE_REALIZADA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    assertThrows(
        IllegalStateException.class,
        () -> usuarioMissaoService.atualizarStatus(usuarioId, 1, request));

    verify(usuarioMissaoRepository, never()).save(any(UsuarioMissao.class));
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }

  @Test
  void naoDeveAlterarAtribuicaoQuandoStatusForOMesmo() {
    Missao missao = criarMissao(1, CategoriaMissao.EXERCICIO);

    UsuarioMissao atribuicao = criarAtribuicao(1, missao, StatusMissao.CONCLUIDA);

    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.CONCLUIDA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId))
        .thenReturn(Optional.of(atribuicao));

    UsuarioMissaoResponse response = usuarioMissaoService.atualizarStatus(usuarioId, 1, request);

    assertEquals(StatusMissao.CONCLUIDA, response.status());

    verify(usuarioMissaoRepository, never()).save(any(UsuarioMissao.class));
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }

  @Test
  void naoDeveAtualizarAtribuicaoDeOutroUsuario() {
    AtualizarStatusMissaoRequest request = new AtualizarStatusMissaoRequest(StatusMissao.IGNORADA);

    when(usuarioMissaoRepository.findByIdAndUsuarioId(1, usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> usuarioMissaoService.atualizarStatus(usuarioId, 1, request));

    verify(usuarioMissaoRepository, never()).save(any(UsuarioMissao.class));
    verifyNoInteractions(movimentacaoXpService, usuarioDiaAtividadeService);
  }
}
