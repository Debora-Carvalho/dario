package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.dario.dto.meditacao.AtualizarMeditacaoParcialRequest;
import br.com.dario.dto.meditacao.AtualizarMeditacaoRequest;
import br.com.dario.dto.meditacao.CriarMeditacaoRequest;
import br.com.dario.dto.meditacao.MeditacaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Meditacao;
import br.com.dario.repository.MeditacaoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MeditacaoServiceTest {

  @Mock private MeditacaoRepository meditacaoRepository;

  @InjectMocks private MeditacaoService meditacaoService;

  private Meditacao meditacao;

  @BeforeEach
  void setUp() {
    meditacao = new Meditacao();
    meditacao.setId(1);
    meditacao.setTitulo("Respire e relaxe");
    meditacao.setDescricao("Uma prática para aliviar a tensão.");
    meditacao.setDuracaoMinutos(3);
    meditacao.setInstrucao("Respire profundamente.");
    meditacao.setAtiva(true);
  }

  @Test
  void deveCriarMeditacaoComSucesso() {
    configurarSave();

    CriarMeditacaoRequest request = new CriarMeditacaoRequest();
    request.setTitulo("Meditação para dormir");
    request.setDescricao("Uma prática para relaxar.");
    request.setDuracaoMinutos(8);
    request.setInstrucao("Relaxe e respire.");
    request.setAtiva(true);

    MeditacaoResponse response = meditacaoService.criar(request);

    assertNotNull(response);
    assertEquals("Meditação para dormir", response.getTitulo());
    assertEquals(8, response.getDuracaoMinutos());
    assertTrue(response.getAtiva());

    verify(meditacaoRepository).save(any(Meditacao.class));
  }

  @Test
  void deveCriarMeditacaoAtivaQuandoStatusNaoForInformado() {
    configurarSave();

    CriarMeditacaoRequest request = new CriarMeditacaoRequest();
    request.setTitulo("Nova meditação");
    request.setDescricao("Descrição da meditação.");
    request.setDuracaoMinutos(5);
    request.setInstrucao("Siga as orientações.");
    request.setAtiva(null);

    MeditacaoResponse response = meditacaoService.criar(request);

    assertTrue(response.getAtiva());
  }

  @Test
  void deveListarTodasAsMeditacoes() {
    Meditacao inativa = criarMeditacaoInativa();

    when(meditacaoRepository.findAll()).thenReturn(List.of(meditacao, inativa));

    List<MeditacaoResponse> response = meditacaoService.listarTodas();

    assertEquals(2, response.size());
    assertTrue(response.get(0).getAtiva());
    assertFalse(response.get(1).getAtiva());
  }

  @Test
  void deveListarSomenteMeditacoesAtivas() {
    when(meditacaoRepository.findByAtivaTrue()).thenReturn(List.of(meditacao));

    List<MeditacaoResponse> response = meditacaoService.listarAtivas();

    assertEquals(1, response.size());
    assertTrue(response.get(0).getAtiva());

    verify(meditacaoRepository).findByAtivaTrue();
  }

  @Test
  void deveBuscarMeditacaoPorId() {
    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));

    MeditacaoResponse response = meditacaoService.buscarPorId(1);

    assertEquals(1, response.getId());
    assertEquals("Respire e relaxe", response.getTitulo());
  }

  @Test
  void deveLancarExcecaoAoBuscarMeditacaoInexistente() {
    when(meditacaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> meditacaoService.buscarPorId(99));

    verify(meditacaoRepository, never()).save(any(Meditacao.class));
  }

  @Test
  void deveAtualizarMeditacaoComSucesso() {
    configurarSave();

    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));

    AtualizarMeditacaoRequest request = new AtualizarMeditacaoRequest();
    request.setTitulo("Respire e descanse");
    request.setDescricao("Descrição atualizada.");
    request.setDuracaoMinutos(6);
    request.setInstrucao("Respire lentamente.");
    request.setAtiva(true);

    MeditacaoResponse response = meditacaoService.atualizar(1, request);

    assertEquals("Respire e descanse", response.getTitulo());
    assertEquals("Descrição atualizada.", response.getDescricao());
    assertEquals(6, response.getDuracaoMinutos());
    assertEquals("Respire lentamente.", response.getInstrucao());
    assertTrue(response.getAtiva());
  }

  @Test
  void deveAtualizarMeditacaoParcialmente() {
    configurarSave();

    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));

    AtualizarMeditacaoParcialRequest request = new AtualizarMeditacaoParcialRequest();

    request.setDuracaoMinutos(10);

    MeditacaoResponse response = meditacaoService.atualizarParcial(1, request);

    assertEquals(10, response.getDuracaoMinutos());
    assertEquals("Respire e relaxe", response.getTitulo());
    assertEquals("Uma prática para aliviar a tensão.", response.getDescricao());
    assertTrue(response.getAtiva());
  }

  @Test
  void deveDesativarMeditacaoSemExcluirRegistro() {
    configurarSave();

    when(meditacaoRepository.findById(1)).thenReturn(Optional.of(meditacao));

    meditacaoService.excluir(1);

    assertFalse(meditacao.getAtiva());
    verify(meditacaoRepository).save(meditacao);
  }

  @Test
  void naoDeveDesativarMeditacaoInexistente() {
    when(meditacaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> meditacaoService.excluir(99));

    verify(meditacaoRepository, never()).save(any(Meditacao.class));
  }

  private void configurarSave() {
    when(meditacaoRepository.save(any(Meditacao.class)))
        .thenAnswer(
            invocation -> {
              Meditacao salva = invocation.getArgument(0);

              if (salva.getId() == null) {
                salva.setId(1);
              }

              return salva;
            });
  }

  private Meditacao criarMeditacaoInativa() {
    Meditacao inativa = new Meditacao();
    inativa.setId(2);
    inativa.setTitulo("Meditação desativada");
    inativa.setDescricao("Descrição.");
    inativa.setDuracaoMinutos(5);
    inativa.setInstrucao("Instrução.");
    inativa.setAtiva(false);
    return inativa;
  }
}
