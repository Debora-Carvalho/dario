package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.dto.usuarioMeditacao.UsuarioMeditacaoResponse;
import br.com.dario.enums.OrigemXp;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Meditacao;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioMeditacao;
import br.com.dario.repository.MeditacaoRepository;
import br.com.dario.repository.UsuarioMeditacaoRepository;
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

@ExtendWith(MockitoExtension.class)
class UsuarioMeditacaoServiceTest {

  @Mock private UsuarioMeditacaoRepository usuarioMeditacaoRepository;

  @Mock private MeditacaoRepository meditacaoRepository;

  @Mock private UsuarioRepository usuarioRepository;

  @Mock private MovimentacaoXpService movimentacaoXpService;

  @Mock private UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  @InjectMocks private UsuarioMeditacaoService usuarioMeditacaoService;

  private UUID usuarioId;
  private Usuario usuario;
  private Meditacao meditacao;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = new Usuario("Usuário Teste", "teste@dario.com", "senha123", LocalDate.of(2000, 1, 1));
    usuario.setId(usuarioId);

    meditacao = new Meditacao();
    meditacao.setId(1);
    meditacao.setTitulo("Respire e relaxe");
    meditacao.setDescricao("Uma prática para aliviar a tensão.");
    meditacao.setDuracaoMinutos(3);
    meditacao.setInstrucao("Respire profundamente.");
    meditacao.setAtiva(true);
  }

  @Test
  void deveRegistrarMeditacaoConcederXpERegistrarDiaAtivo() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));
    configurarSave();

    UsuarioMeditacaoResponse response = usuarioMeditacaoService.registrar(usuarioId, 1);

    assertNotNull(response);
    assertEquals(1, response.getId());
    assertEquals(1, response.getMeditacaoId());
    assertEquals("Respire e relaxe", response.getTitulo());
    assertEquals(3, response.getDuracaoMinutos());
    assertNotNull(response.getDataRealizacao());

    verify(usuarioMeditacaoRepository).save(any(UsuarioMeditacao.class));
    verify(movimentacaoXpService).registrar(usuario, OrigemXp.MEDITACAO, 1, 20);
    verify(usuarioDiaAtividadeService).registrarDiaAtivo(usuarioId);
  }

  @Test
  void devePermitirRegistrarMesmaMeditacaoMaisDeUmaVezNoMesmoDia() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));
    configurarSave();

    UsuarioMeditacaoResponse primeiraRealizacao = usuarioMeditacaoService.registrar(usuarioId, 1);
    UsuarioMeditacaoResponse segundaRealizacao = usuarioMeditacaoService.registrar(usuarioId, 1);

    assertNotNull(primeiraRealizacao);
    assertNotNull(segundaRealizacao);

    verify(usuarioMeditacaoRepository, org.mockito.Mockito.times(2))
        .save(any(UsuarioMeditacao.class));

    verify(movimentacaoXpService, org.mockito.Mockito.times(2))
        .registrar(usuario, OrigemXp.MEDITACAO, 1, 20);

    verify(usuarioDiaAtividadeService, org.mockito.Mockito.times(2)).registrarDiaAtivo(usuarioId);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> usuarioMeditacaoService.registrar(usuarioId, 1));

    verify(meditacaoRepository, never()).findById(any());
    verify(usuarioMeditacaoRepository, never()).save(any());
    verify(movimentacaoXpService, never()).registrar(any(), any(), any(), any());
    verify(usuarioDiaAtividadeService, never()).registrarDiaAtivo(any());
  }

  @Test
  void deveLancarExcecaoQuandoMeditacaoNaoExistir() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(meditacaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> usuarioMeditacaoService.registrar(usuarioId, 99));

    verify(usuarioMeditacaoRepository, never()).save(any());
    verify(movimentacaoXpService, never()).registrar(any(), any(), any(), any());
    verify(usuarioDiaAtividadeService, never()).registrarDiaAtivo(any());
  }

  @Test
  void naoDeveRegistrarMeditacaoInativa() {
    meditacao.setAtiva(false);

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));

    assertThrows(
        IllegalArgumentException.class, () -> usuarioMeditacaoService.registrar(usuarioId, 1));

    verify(usuarioMeditacaoRepository, never()).save(any());
    verify(movimentacaoXpService, never()).registrar(any(), any(), any(), any());
    verify(usuarioDiaAtividadeService, never()).registrarDiaAtivo(any());
  }

  @Test
  void naoDeveRegistrarDiaAtivoQuandoConcessaoDeXpFalhar() {
    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));
    configurarSave();

    org.mockito.Mockito.doThrow(new IllegalStateException("Falha ao conceder XP"))
        .when(movimentacaoXpService)
        .registrar(usuario, OrigemXp.MEDITACAO, 1, 20);

    assertThrows(
        IllegalStateException.class, () -> usuarioMeditacaoService.registrar(usuarioId, 1));

    verify(usuarioMeditacaoRepository).save(any(UsuarioMeditacao.class));
    verify(usuarioDiaAtividadeService, never()).registrarDiaAtivo(any());
  }

  @Test
  void deveListarHistoricoDoUsuario() {
    UsuarioMeditacao primeira = criarRealizacao(1, LocalDate.of(2026, 12, 17));
    UsuarioMeditacao segunda = criarRealizacao(2, LocalDate.of(2026, 12, 18));

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(usuarioMeditacaoRepository.findByUsuarioId(usuarioId))
        .thenReturn(List.of(primeira, segunda));

    List<UsuarioMeditacaoResponse> response = usuarioMeditacaoService.listarHistorico(usuarioId);

    assertEquals(2, response.size());
    assertEquals("Respire e relaxe", response.get(0).getTitulo());
    assertEquals("Respire e relaxe", response.get(1).getTitulo());
  }

  @Test
  void deveListarMeditacoesPorData() {
    LocalDate data = LocalDate.of(2026, 12, 18);
    UsuarioMeditacao realizacao = criarRealizacao(1, data);

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(usuarioMeditacaoRepository.findByUsuarioIdAndDataRealizacao(usuarioId, data))
        .thenReturn(List.of(realizacao));

    List<UsuarioMeditacaoResponse> response =
        usuarioMeditacaoService.listarPorData(usuarioId, data);

    assertEquals(1, response.size());
    assertEquals(data, response.get(0).getDataRealizacao());
  }

  @Test
  void deveListarMeditacoesPorPeriodo() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 18);

    UsuarioMeditacao realizacao = criarRealizacao(1, LocalDate.of(2026, 12, 10));

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(usuarioMeditacaoRepository.findByUsuarioIdAndDataRealizacaoBetween(usuarioId, inicio, fim))
        .thenReturn(List.of(realizacao));

    List<UsuarioMeditacaoResponse> response =
        usuarioMeditacaoService.listarPorPeriodo(usuarioId, inicio, fim);

    assertEquals(1, response.size());
    assertEquals(LocalDate.of(2026, 12, 10), response.get(0).getDataRealizacao());
  }

  @Test
  void naoDeveListarHistoricoComPeriodoInvalido() {
    LocalDate inicio = LocalDate.of(2026, 12, 18);
    LocalDate fim = LocalDate.of(2026, 12, 1);

    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);

    assertThrows(
        IllegalArgumentException.class,
        () -> usuarioMeditacaoService.listarPorPeriodo(usuarioId, inicio, fim));

    verify(usuarioMeditacaoRepository, never())
        .findByUsuarioIdAndDataRealizacaoBetween(any(), any(), any());
  }

  @Test
  void naoDeveListarHistoricoComDatasNulas() {
    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);

    assertThrows(
        IllegalArgumentException.class,
        () -> usuarioMeditacaoService.listarPorPeriodo(usuarioId, null, null));

    verify(usuarioMeditacaoRepository, never())
        .findByUsuarioIdAndDataRealizacaoBetween(any(), any(), any());
  }

  @Test
  void deveContarRealizacoesDoUsuario() {
    when(usuarioRepository.existsById(usuarioId)).thenReturn(true);
    when(usuarioMeditacaoRepository.countByUsuarioId(usuarioId)).thenReturn(5L);

    long total = usuarioMeditacaoService.contarRealizacoes(usuarioId);

    assertEquals(5L, total);
  }

  @Test
  void naoDeveConsultarHistoricoDeUsuarioInexistente() {
    when(usuarioRepository.existsById(usuarioId)).thenReturn(false);

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> usuarioMeditacaoService.listarHistorico(usuarioId));

    verify(usuarioMeditacaoRepository, never()).findByUsuarioId(any());
  }

  private void configurarSave() {
    org.mockito.Mockito.when(usuarioMeditacaoRepository.save(any(UsuarioMeditacao.class)))
        .thenAnswer(
            invocation -> {
              UsuarioMeditacao realizacao = invocation.getArgument(0);
              realizacao.setId(1);
              realizacao.setDataRealizacao(LocalDate.now());
              return realizacao;
            });
  }

  private UsuarioMeditacao criarRealizacao(Integer id, LocalDate data) {
    UsuarioMeditacao realizacao = new UsuarioMeditacao();
    realizacao.setId(id);
    realizacao.setUsuario(usuario);
    realizacao.setMeditacao(meditacao);
    realizacao.setDataRealizacao(data);
    return realizacao;
  }
}
