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
import br.com.dario.repository.MissaoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MissaoServiceTest {

  @Mock private MissaoRepository missaoRepository;

  @InjectMocks private MissaoService missaoService;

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

  @Test
  void deveCriarMissao() {
    CriarMissaoRequest request =
        new CriarMissaoRequest(
            "Caminhada diária",
            "Faça uma caminhada de pelo menos 20 minutos.",
            CategoriaMissao.EXERCICIO,
            50,
            true);

    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.criar(request);

    assertNotNull(response);
    assertEquals("Caminhada diária", response.titulo());
    assertEquals(CategoriaMissao.EXERCICIO, response.categoria());
    assertEquals(50, response.xp());
    assertTrue(response.disponivel());

    verify(missaoRepository).save(any(Missao.class));
  }

  @Test
  void deveListarTodasAsMissoes() {
    Missao missao = criarMissao();

    when(missaoRepository.findAll()).thenReturn(List.of(missao));

    List<MissaoResponse> response = missaoService.listarTodas();

    assertEquals(1, response.size());
    assertEquals("Caminhada diária", response.get(0).titulo());

    verify(missaoRepository).findAll();
  }

  @Test
  void deveRetornarListaVaziaQuandoNaoExistiremMissoes() {
    when(missaoRepository.findAll()).thenReturn(List.of());

    List<MissaoResponse> response = missaoService.listarTodas();

    assertTrue(response.isEmpty());

    verify(missaoRepository).findAll();
  }

  @Test
  void deveBuscarMissaoPorId() {
    Missao missao = criarMissao();

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));

    MissaoResponse response = missaoService.buscarPorId(1);

    assertNotNull(response);
    assertEquals(1, response.id());
    assertEquals("Caminhada diária", response.titulo());

    verify(missaoRepository).findById(1);
  }

  @Test
  void deveLancarExcecaoQuandoMissaoNaoExistirNaBusca() {
    when(missaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> missaoService.buscarPorId(99));

    verify(missaoRepository).findById(99);
  }

  @Test
  void deveAtualizarMissao() {
    Missao missao = criarMissao();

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

    MissaoResponse response = missaoService.atualizar(1, request);

    assertEquals("Corrida diária", response.titulo());
    assertEquals("Faça uma corrida de pelo menos 30 minutos.", response.descricao());
    assertEquals(80, response.xp());
    assertTrue(response.disponivel());

    verify(missaoRepository).findById(1);
    verify(missaoRepository).save(missao);
  }

  @Test
  void deveAtualizarMissaoParcialmente() {
    Missao missao = criarMissao();

    AtualizarMissaoParcialRequest request = new AtualizarMissaoParcialRequest();
    request.setTitulo("Caminhada de 30 minutos");

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));
    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MissaoResponse response = missaoService.atualizarParcial(1, request);

    assertEquals("Caminhada de 30 minutos", response.titulo());

    // Os campos não enviados devem permanecer inalterados.
    assertEquals(missao.getDescricao(), response.descricao());
    assertEquals(CategoriaMissao.EXERCICIO, response.categoria());
    assertEquals(50, response.xp());

    verify(missaoRepository).findById(1);
    verify(missaoRepository).save(missao);
  }

  @Test
  void deveLancarExcecaoQuandoMissaoNaoExistirNaAtualizacao() {
    AtualizarMissaoRequest request =
        new AtualizarMissaoRequest(
            "Nova missão", "Descrição da missão.", CategoriaMissao.AUTOCUIDADO, 30, true);

    when(missaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> missaoService.atualizar(99, request));

    verify(missaoRepository, never()).save(any(Missao.class));
  }

  @Test
  void deveExcluirMissaoLogicamente() {
    Missao missao = criarMissao();

    when(missaoRepository.findById(1)).thenReturn(Optional.of(missao));
    when(missaoRepository.save(any(Missao.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    missaoService.excluir(1);

    assertFalse(missao.getDisponivel());

    verify(missaoRepository).findById(1);
    verify(missaoRepository).save(missao);
  }

  @Test
  void naoDeveExcluirMissaoInexistente() {
    when(missaoRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> missaoService.excluir(99));

    verify(missaoRepository, never()).save(any(Missao.class));
  }
}
