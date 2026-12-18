package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.dario.dto.campanha.AtualizarCampanhaParcialRequest;
import br.com.dario.dto.campanha.AtualizarCampanhaRequest;
import br.com.dario.dto.campanha.CampanhaResponse;
import br.com.dario.dto.campanha.CriarCampanhaRequest;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Campanha;
import br.com.dario.repository.CampanhaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CampanhaServiceTest {

  @Mock private CampanhaRepository campanhaRepository;

  @InjectMocks private CampanhaService campanhaService;

  private Campanha criarCampanhaRecorrente() {
    Campanha campanha =
        new Campanha(
            "Janeiro Branco",
            "Campanha de conscientização sobre saúde mental.",
            "Saúde mental",
            true,
            1,
            1,
            1,
            31,
            null,
            null,
            "#A78BC2");
    campanha.setId(1);
    return campanha;
  }

  private Campanha criarCampanhaExcepcional() {
    Campanha campanha =
        new Campanha(
            "Campanha especial",
            "Campanha com período específico.",
            "Prevenção",
            false,
            null,
            null,
            null,
            null,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 31),
            "#315B91");
    campanha.setId(2);
    return campanha;
  }

  private CriarCampanhaRequest criarRequestRecorrente() {
    CriarCampanhaRequest request = new CriarCampanhaRequest();
    request.setTitulo("Janeiro Branco");
    request.setDescricao("Campanha de conscientização sobre saúde mental.");
    request.setCategoria("Saúde mental");
    request.setRecorrente(true);
    request.setMesInicio(1);
    request.setDiaInicio(1);
    request.setMesFim(1);
    request.setDiaFim(31);
    request.setCorFaixa("#A78BC2");
    return request;
  }

  private CriarCampanhaRequest criarRequestExcepcional() {
    CriarCampanhaRequest request = new CriarCampanhaRequest();
    request.setTitulo("Campanha especial");
    request.setDescricao("Campanha com período específico.");
    request.setCategoria("Prevenção");
    request.setRecorrente(false);
    request.setDataInicio(LocalDate.of(2026, 12, 1));
    request.setDataFim(LocalDate.of(2026, 12, 31));
    request.setCorFaixa("#315B91");
    return request;
  }

  @Test
  void deveCriarCampanhaRecorrente() {
    CriarCampanhaRequest request = criarRequestRecorrente();

    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CampanhaResponse response = campanhaService.criar(request);

    assertNotNull(response);
    assertEquals("Janeiro Branco", response.getTitulo());
    assertTrue(response.getRecorrente());
    assertEquals(1, response.getMesInicio());
    assertEquals(1, response.getDiaInicio());
    assertEquals("#A78BC2", response.getCorFaixa());
    assertTrue(response.getAtiva());

    verify(campanhaRepository).save(any(Campanha.class));
  }

  @Test
  void deveCriarCampanhaComDatasEspecificas() {
    CriarCampanhaRequest request = criarRequestExcepcional();

    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CampanhaResponse response = campanhaService.criar(request);

    assertNotNull(response);
    assertEquals("Campanha especial", response.getTitulo());
    assertFalse(response.getRecorrente());
    assertEquals(LocalDate.of(2026, 12, 1), response.getDataInicio());
    assertEquals(LocalDate.of(2026, 12, 31), response.getDataFim());

    verify(campanhaRepository).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaSemInformarRecorrencia() {
    CriarCampanhaRequest request = criarRequestRecorrente();
    request.setRecorrente(null);

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaRecorrenteComDatasEspecificas() {
    CriarCampanhaRequest request = criarRequestRecorrente();
    request.setDataInicio(LocalDate.of(2026, 1, 1));

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaComRecorrenciaInvalida() {
    CriarCampanhaRequest request = criarRequestRecorrente();
    request.setMesInicio(13);

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaRecorrenteComDiaInvalido() {
    CriarCampanhaRequest request = criarRequestRecorrente();
    request.setMesInicio(2);
    request.setDiaInicio(30);

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaExcepcionalComPeriodoInvertido() {
    CriarCampanhaRequest request = criarRequestExcepcional();
    request.setDataInicio(LocalDate.of(2026, 12, 31));
    request.setDataFim(LocalDate.of(2026, 12, 1));

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void naoDeveCriarCampanhaExcepcionalComCamposDeRecorrencia() {
    CriarCampanhaRequest request = criarRequestExcepcional();
    request.setMesInicio(1);

    assertThrows(IllegalArgumentException.class, () -> campanhaService.criar(request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void deveListarTodasAsCampanhasAtivas() {
    Campanha ativa = criarCampanhaRecorrente();
    Campanha inativa = criarCampanhaExcepcional();
    inativa.setAtiva(false);

    when(campanhaRepository.findAll()).thenReturn(List.of(ativa, inativa));

    List<CampanhaResponse> response = campanhaService.listarTodas();

    assertEquals(1, response.size());
    assertEquals("Janeiro Branco", response.get(0).getTitulo());

    verify(campanhaRepository).findAll();
  }

  @Test
  void deveListarCampanhasAtivas() {
    Campanha campanha = criarCampanhaRecorrente();

    when(campanhaRepository.findByAtivaTrue()).thenReturn(List.of(campanha));

    List<CampanhaResponse> response = campanhaService.listarAtivas();

    assertEquals(1, response.size());
    assertTrue(response.get(0).getAtiva());

    verify(campanhaRepository).findByAtivaTrue();
  }

  @Test
  void deveListarCampanhasPorCategoria() {
    Campanha campanha = criarCampanhaRecorrente();

    when(campanhaRepository.findByAtivaTrueAndCategoria("Saúde mental"))
        .thenReturn(List.of(campanha));

    List<CampanhaResponse> response = campanhaService.listarPorCategoria("Saúde mental");

    assertEquals(1, response.size());
    assertEquals("Saúde mental", response.get(0).getCategoria());

    verify(campanhaRepository).findByAtivaTrueAndCategoria("Saúde mental");
  }

  @Test
  void deveBuscarCampanhaPorId() {
    Campanha campanha = criarCampanhaRecorrente();

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));

    CampanhaResponse response = campanhaService.buscarPorId(1);

    assertEquals(1, response.getId());
    assertEquals("Janeiro Branco", response.getTitulo());

    verify(campanhaRepository).findById(1);
  }

  @Test
  void naoDeveBuscarCampanhaInexistente() {
    when(campanhaRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> campanhaService.buscarPorId(99));

    verify(campanhaRepository).findById(99);
  }

  @Test
  void naoDeveBuscarCampanhaInativa() {
    Campanha campanha = criarCampanhaRecorrente();
    campanha.setAtiva(false);

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));

    assertThrows(RecursoNaoEncontradoException.class, () -> campanhaService.buscarPorId(1));
  }

  @Test
  void deveListarCampanhasExcepcionaisPorPeriodo() {
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fim = LocalDate.of(2026, 12, 31);
    Campanha campanha = criarCampanhaExcepcional();

    when(campanhaRepository
            .findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                fim, inicio))
        .thenReturn(List.of(campanha));
    when(campanhaRepository.findByAtivaTrueAndRecorrenteTrue()).thenReturn(List.of());

    List<CampanhaResponse> response = campanhaService.listarPorPeriodo(inicio, fim);

    assertEquals(1, response.size());
    assertEquals("Campanha especial", response.get(0).getTitulo());
  }

  @Test
  void deveEncontrarCampanhaRecorrenteNoPeriodo() {
    LocalDate inicio = LocalDate.of(2027, 1, 10);
    LocalDate fim = LocalDate.of(2027, 1, 20);
    Campanha campanha = criarCampanhaRecorrente();

    when(campanhaRepository
            .findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                fim, inicio))
        .thenReturn(List.of());
    when(campanhaRepository.findByAtivaTrueAndRecorrenteTrue()).thenReturn(List.of(campanha));

    List<CampanhaResponse> response = campanhaService.listarPorPeriodo(inicio, fim);

    assertEquals(1, response.size());
    assertEquals("Janeiro Branco", response.get(0).getTitulo());
  }

  @Test
  void deveEncontrarCampanhaRecorrenteQueAtravessaViradaDoAno() {
    LocalDate inicio = LocalDate.of(2027, 1, 1);
    LocalDate fim = LocalDate.of(2027, 1, 10);

    Campanha campanha =
        new Campanha(
            "Campanha de verão",
            "Campanha que atravessa a virada do ano.",
            "Prevenção",
            true,
            11,
            15,
            1,
            15,
            null,
            null,
            "#315B91");

    campanha.setId(3);

    when(campanhaRepository
            .findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                fim, inicio))
        .thenReturn(List.of());
    when(campanhaRepository.findByAtivaTrueAndRecorrenteTrue()).thenReturn(List.of(campanha));

    List<CampanhaResponse> response = campanhaService.listarPorPeriodo(inicio, fim);

    assertEquals(1, response.size());
    assertEquals("Campanha de verão", response.get(0).getTitulo());
  }

  @Test
  void deveEncontrarRecorrenciaEmAnoBissexto() {
    LocalDate inicio = LocalDate.of(2024, 2, 29);
    LocalDate fim = LocalDate.of(2024, 2, 29);

    Campanha campanha =
        new Campanha(
            "Campanha anual",
            "Campanha com ocorrência em 29 de fevereiro.",
            "Prevenção",
            true,
            2,
            29,
            2,
            29,
            null,
            null,
            "#315B91");

    campanha.setId(4);

    when(campanhaRepository
            .findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                fim, inicio))
        .thenReturn(List.of());
    when(campanhaRepository.findByAtivaTrueAndRecorrenteTrue()).thenReturn(List.of(campanha));

    List<CampanhaResponse> response = campanhaService.listarPorPeriodo(inicio, fim);

    assertEquals(1, response.size());
    assertEquals("Campanha anual", response.get(0).getTitulo());
  }

  @Test
  void naoDeveListarCampanhasQuandoPeriodoForInvalido() {
    LocalDate inicio = LocalDate.of(2026, 12, 31);
    LocalDate fim = LocalDate.of(2026, 12, 1);

    assertThrows(
        IllegalArgumentException.class, () -> campanhaService.listarPorPeriodo(inicio, fim));

    verifyNoInteractions(campanhaRepository);
  }

  @Test
  void deveAtualizarCampanha() {
    Campanha campanha = criarCampanhaRecorrente();

    AtualizarCampanhaRequest request = new AtualizarCampanhaRequest();
    request.setTitulo("Janeiro Branco atualizado");
    request.setDescricao("Nova descrição.");
    request.setCategoria("Saúde mental");
    request.setRecorrente(true);
    request.setMesInicio(1);
    request.setDiaInicio(1);
    request.setMesFim(1);
    request.setDiaFim(31);
    request.setCorFaixa("#A78BC2");

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));
    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CampanhaResponse response = campanhaService.atualizar(1, request);

    assertEquals("Janeiro Branco atualizado", response.getTitulo());
    assertEquals("Nova descrição.", response.getDescricao());
    assertTrue(response.getRecorrente());

    verify(campanhaRepository).save(campanha);
  }

  @Test
  void naoDeveAtualizarCampanhaInexistente() {
    when(campanhaRepository.findById(99)).thenReturn(Optional.empty());

    AtualizarCampanhaRequest request = new AtualizarCampanhaRequest();

    assertThrows(RecursoNaoEncontradoException.class, () -> campanhaService.atualizar(99, request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void deveAtualizarCampanhaParcialmente() {
    Campanha campanha = criarCampanhaRecorrente();

    AtualizarCampanhaParcialRequest request = new AtualizarCampanhaParcialRequest();
    request.setTitulo("Janeiro Branco atualizado");

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));
    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CampanhaResponse response = campanhaService.atualizarParcialmente(1, request);

    assertEquals("Janeiro Branco atualizado", response.getTitulo());
    assertEquals("Saúde mental", response.getCategoria());
    assertTrue(response.getRecorrente());
    assertEquals(1, response.getMesInicio());

    verify(campanhaRepository).save(campanha);
  }

  @Test
  void deveConverterCampanhaRecorrenteEmExcepcionalNoPatch() {
    Campanha campanha = criarCampanhaRecorrente();

    AtualizarCampanhaParcialRequest request = new AtualizarCampanhaParcialRequest();
    request.setRecorrente(false);
    request.setDataInicio(LocalDate.of(2027, 1, 1));
    request.setDataFim(LocalDate.of(2027, 1, 31));

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));
    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CampanhaResponse response = campanhaService.atualizarParcialmente(1, request);

    assertFalse(response.getRecorrente());
    assertNull(response.getMesInicio());
    assertNull(response.getDiaInicio());
    assertEquals(LocalDate.of(2027, 1, 1), response.getDataInicio());
    assertEquals(LocalDate.of(2027, 1, 31), response.getDataFim());

    verify(campanhaRepository).save(campanha);
  }

  @Test
  void naoDeveSalvarPatchComPeriodoInvalido() {
    Campanha campanha = criarCampanhaRecorrente();

    AtualizarCampanhaParcialRequest request = new AtualizarCampanhaParcialRequest();
    request.setDiaInicio(32);

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));

    assertThrows(
        IllegalArgumentException.class, () -> campanhaService.atualizarParcialmente(1, request));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }

  @Test
  void deveExcluirCampanhaLogicamente() {
    Campanha campanha = criarCampanhaRecorrente();

    when(campanhaRepository.findById(1)).thenReturn(Optional.of(campanha));
    when(campanhaRepository.save(any(Campanha.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    campanhaService.excluir(1);

    assertFalse(campanha.getAtiva());

    verify(campanhaRepository).save(campanha);
  }

  @Test
  void naoDeveExcluirCampanhaInexistente() {
    when(campanhaRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(RecursoNaoEncontradoException.class, () -> campanhaService.excluir(99));

    verify(campanhaRepository, never()).save(any(Campanha.class));
  }
}
