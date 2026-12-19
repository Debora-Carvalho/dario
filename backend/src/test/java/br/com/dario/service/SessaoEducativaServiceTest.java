package br.com.dario.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import br.com.dario.dto.educacao.opcao.OpcaoEtapaApresentacaoResponse;
import br.com.dario.dto.educacao.resposta.RegistrarRespostaEducativaRequest;
import br.com.dario.dto.educacao.resposta.RespostaEducativaResponse;
import br.com.dario.dto.educacao.sessao.IniciarSessaoEducativaRequest;
import br.com.dario.dto.educacao.sessao.SessaoEducativaResponse;
import br.com.dario.enums.OrigemXp;
import br.com.dario.enums.StatusSessaoEducativa;
import br.com.dario.enums.TipoEtapaEducativa;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.ConteudoEducativo;
import br.com.dario.model.EtapaEducativa;
import br.com.dario.model.OpcaoEtapa;
import br.com.dario.model.RespostaEducativa;
import br.com.dario.model.SessaoEducativa;
import br.com.dario.model.Usuario;
import br.com.dario.repository.ConteudoEducativoRepository;
import br.com.dario.repository.EtapaEducativaRepository;
import br.com.dario.repository.OpcaoEtapaRepository;
import br.com.dario.repository.RespostaEducativaRepository;
import br.com.dario.repository.SessaoEducativaRepository;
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
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class SessaoEducativaServiceTest {

  @Mock private SessaoEducativaRepository sessaoEducativaRepository;
  @Mock private ConteudoEducativoRepository conteudoEducativoRepository;
  @Mock private EtapaEducativaRepository etapaEducativaRepository;
  @Mock private OpcaoEtapaRepository opcaoEtapaRepository;
  @Mock private RespostaEducativaRepository respostaEducativaRepository;
  @Mock private UsuarioRepository usuarioRepository;
  @Mock private OpcaoEtapaService opcaoEtapaService;
  @Mock private MovimentacaoXpService movimentacaoXpService;
  @Mock private Authentication authentication;

  @InjectMocks private SessaoEducativaService service;

  private UUID usuarioId;
  private Usuario usuario;
  private ConteudoEducativo conteudo;
  private EtapaEducativa mensagem;
  private EtapaEducativa pergunta;
  private EtapaEducativa finalizacao;
  private SessaoEducativa sessao;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();

    usuario = mock(Usuario.class);
    conteudo = mock(ConteudoEducativo.class);

    mensagem = mock(EtapaEducativa.class);
    pergunta = mock(EtapaEducativa.class);
    finalizacao = mock(EtapaEducativa.class);

    sessao = new SessaoEducativa(usuario, conteudo, pergunta);
    sessao.setId(10);
  }

  private void autenticar() {
    when(authentication.isAuthenticated()).thenReturn(true);
    when(authentication.getName()).thenReturn(usuarioId.toString());
  }

  private void configurarConteudo() {
    lenient().when(conteudo.getId()).thenReturn(1);
    lenient().when(conteudo.getTitulo()).thenReturn("Mitos e verdades sobre dengue");
    lenient().when(conteudo.getDisponivel()).thenReturn(true);
  }

  private void configurarMensagem() {
    lenient().when(mensagem.getId()).thenReturn(1);
    lenient().when(mensagem.getConteudo()).thenReturn(conteudo);
    lenient().when(mensagem.getTipo()).thenReturn(TipoEtapaEducativa.MENSAGEM);
    lenient().when(mensagem.getTexto()).thenReturn("Vamos conversar sobre dengue.");
    lenient().when(mensagem.getOrdem()).thenReturn(1);
    lenient().when(mensagem.getProximaEtapaId()).thenReturn(2);
  }

  private void configurarPergunta() {
    lenient().when(pergunta.getId()).thenReturn(2);
    lenient().when(pergunta.getConteudo()).thenReturn(conteudo);
    lenient().when(pergunta.getTipo()).thenReturn(TipoEtapaEducativa.PERGUNTA);
    lenient().when(pergunta.getTexto()).thenReturn("A dengue é transmitida por mosquitos?");
    lenient().when(pergunta.getOrdem()).thenReturn(2);
  }

  private void configurarFinalizacao() {
    lenient().when(finalizacao.getId()).thenReturn(3);
    lenient().when(finalizacao.getConteudo()).thenReturn(conteudo);
    lenient().when(finalizacao.getTipo()).thenReturn(TipoEtapaEducativa.FINALIZACAO);
    lenient().when(finalizacao.getTexto()).thenReturn("Você concluiu esta atividade!");
    lenient().when(finalizacao.getOrdem()).thenReturn(3);
  }

  private void configurarSessao() {
    configurarConteudo();
    configurarPergunta();
    sessao.definirEtapaAtual(pergunta);
  }

  private void prepararBuscaSessao() {
    autenticar();
    configurarSessao();

    when(sessaoEducativaRepository.findByIdAndUsuario_Id(10, usuarioId))
        .thenReturn(Optional.of(sessao));
  }

  @Test
  void deveIniciarSessaoComPrimeiraEtapa() {
    autenticar();
    configurarConteudo();
    configurarMensagem();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(conteudoEducativoRepository.findById(1)).thenReturn(Optional.of(conteudo));
    when(etapaEducativaRepository.findFirstByConteudo_IdOrderByOrdemAsc(1))
        .thenReturn(Optional.of(mensagem));
    when(sessaoEducativaRepository.save(any(SessaoEducativa.class)))
        .thenAnswer(
            invocation -> {
              SessaoEducativa salva = invocation.getArgument(0);
              salva.setId(10);
              return salva;
            });

    SessaoEducativaResponse response =
        service.iniciar(new IniciarSessaoEducativaRequest(1), authentication);

    assertNotNull(response);
    assertEquals(10, response.id());
    assertEquals(1, response.conteudoId());
    assertEquals(StatusSessaoEducativa.EM_ANDAMENTO, response.status());
    assertEquals(1, response.etapaAtual().id());

    verify(sessaoEducativaRepository).save(any(SessaoEducativa.class));
    verifyNoInteractions(movimentacaoXpService);
  }

  @Test
  void deveLancarExcecaoQuandoUsuarioNaoExiste() {
    autenticar();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.iniciar(new IniciarSessaoEducativaRequest(1), authentication));

    verifyNoInteractions(conteudoEducativoRepository);
  }

  @Test
  void deveLancarExcecaoQuandoConteudoNaoExiste() {
    autenticar();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(conteudoEducativoRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.iniciar(new IniciarSessaoEducativaRequest(1), authentication));
  }

  @Test
  void deveImpedirInicioDeConteudoIndisponivel() {
    autenticar();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(conteudoEducativoRepository.findById(1)).thenReturn(Optional.of(conteudo));
    when(conteudo.getDisponivel()).thenReturn(false);

    assertThrows(
        IllegalStateException.class,
        () -> service.iniciar(new IniciarSessaoEducativaRequest(1), authentication));

    verify(etapaEducativaRepository, never()).findFirstByConteudo_IdOrderByOrdemAsc(anyInt());
  }

  @Test
  void deveImpedirInicioDeConteudoSemEtapas() {
    autenticar();
    configurarConteudo();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(conteudoEducativoRepository.findById(1)).thenReturn(Optional.of(conteudo));
    when(etapaEducativaRepository.findFirstByConteudo_IdOrderByOrdemAsc(1))
        .thenReturn(Optional.empty());

    assertThrows(
        IllegalStateException.class,
        () -> service.iniciar(new IniciarSessaoEducativaRequest(1), authentication));
  }

  @Test
  void deveConcluirSessaoImediatamenteQuandoPrimeiraEtapaForFinalizacao() {
    autenticar();
    configurarConteudo();
    configurarFinalizacao();

    when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
    when(conteudoEducativoRepository.findById(1)).thenReturn(Optional.of(conteudo));
    when(etapaEducativaRepository.findFirstByConteudo_IdOrderByOrdemAsc(1))
        .thenReturn(Optional.of(finalizacao));
    when(sessaoEducativaRepository.save(any(SessaoEducativa.class)))
        .thenAnswer(
            invocation -> {
              SessaoEducativa salva = invocation.getArgument(0);
              salva.setId(10);
              return salva;
            });

    SessaoEducativaResponse response =
        service.iniciar(new IniciarSessaoEducativaRequest(1), authentication);

    assertEquals(StatusSessaoEducativa.CONCLUIDA, response.status());
    assertTrue(response.xpConcedido());
    assertNotNull(response.concluidaEm());

    verify(movimentacaoXpService).registrar(usuario, OrigemXp.EDUCACAO, 10, 25);
  }

  @Test
  void deveListarSessoesDoUsuarioAutenticado() {
    autenticar();
    configurarSessao();

    when(sessaoEducativaRepository.findByUsuario_IdOrderByIniciadaEmDesc(usuarioId))
        .thenReturn(List.of(sessao));

    List<SessaoEducativaResponse> response = service.listarMinhasSessoes(authentication);

    assertEquals(1, response.size());
    assertEquals(10, response.get(0).id());
  }

  @Test
  void deveBuscarSessaoDoProprioUsuario() {
    prepararBuscaSessao();

    SessaoEducativaResponse response = service.buscarMinhaSessao(10, authentication);

    assertEquals(10, response.id());
    verify(sessaoEducativaRepository).findByIdAndUsuario_Id(10, usuarioId);
  }

  @Test
  void deveImpedirConsultaDeSessaoDeOutroUsuario() {
    autenticar();

    when(sessaoEducativaRepository.findByIdAndUsuario_Id(10, usuarioId))
        .thenReturn(Optional.empty());

    assertThrows(
        RecursoNaoEncontradoException.class, () -> service.buscarMinhaSessao(10, authentication));
  }

  @Test
  void deveRegistrarRespostaEConcluirSessaoComVinteECincoXp() {
    prepararBuscaSessao();
    configurarFinalizacao();

    OpcaoEtapa opcao = mock(OpcaoEtapa.class);
    when(opcao.getId()).thenReturn(4);
    when(opcao.getEtapa()).thenReturn(pergunta);
    when(opcao.getTexto()).thenReturn("Mito");
    when(opcao.getCorreta()).thenReturn(true);
    when(opcao.getExplicacao()).thenReturn("A transmissão ocorre pelo mosquito.");
    when(opcao.getProximaEtapaId()).thenReturn(3);

    when(respostaEducativaRepository.existsBySessao_IdAndEtapa_Id(10, 2)).thenReturn(false);
    when(opcaoEtapaRepository.findById(4)).thenReturn(Optional.of(opcao));
    when(etapaEducativaRepository.findByIdAndConteudo_Id(3, 1))
        .thenReturn(Optional.of(finalizacao));

    RegistrarRespostaEducativaRequest request = new RegistrarRespostaEducativaRequest(2, 4);

    RespostaEducativaResponse response = service.registrarResposta(10, request, authentication);

    assertNotNull(response);
    assertEquals(4, response.opcaoId());
    assertEquals(2, response.etapaId());
    assertTrue(response.correta());

    assertEquals(StatusSessaoEducativa.CONCLUIDA, sessao.getStatus());
    assertTrue(sessao.getXpConcedido());
    assertNotNull(sessao.getConcluidaEm());

    verify(respostaEducativaRepository).save(any(RespostaEducativa.class));
    verify(movimentacaoXpService).registrar(usuario, OrigemXp.EDUCACAO, 10, 25);
    verify(sessaoEducativaRepository).save(sessao);
  }

  @Test
  void deveImpedirRespostaEmSessaoConcluida() {
    prepararBuscaSessao();
    sessao.setStatus(StatusSessaoEducativa.CONCLUIDA);

    assertThrows(
        IllegalStateException.class,
        () ->
            service.registrarResposta(
                10, new RegistrarRespostaEducativaRequest(2, 4), authentication));

    verifyNoInteractions(opcaoEtapaRepository);
  }

  @Test
  void deveImpedirRespostaQuandoEtapaAtualNaoForPergunta() {
    prepararBuscaSessao();
    configurarMensagem();
    sessao.definirEtapaAtual(mensagem);

    assertThrows(
        IllegalStateException.class,
        () ->
            service.registrarResposta(
                10, new RegistrarRespostaEducativaRequest(1, 4), authentication));
  }

  @Test
  void deveImpedirRespostaEmEtapaDiferenteDaAtual() {
    prepararBuscaSessao();

    assertThrows(
        IllegalArgumentException.class,
        () ->
            service.registrarResposta(
                10, new RegistrarRespostaEducativaRequest(1, 4), authentication));
  }

  @Test
  void deveImpedirRespostaDuplicadaNaMesmaPergunta() {
    prepararBuscaSessao();

    when(respostaEducativaRepository.existsBySessao_IdAndEtapa_Id(10, 2)).thenReturn(true);

    assertThrows(
        IllegalStateException.class,
        () ->
            service.registrarResposta(
                10, new RegistrarRespostaEducativaRequest(2, 4), authentication));

    verifyNoInteractions(opcaoEtapaRepository);
  }

  @Test
  void deveImpedirSelecaoDeOpcaoDeOutraPergunta() {
    prepararBuscaSessao();

    EtapaEducativa outraPergunta = mock(EtapaEducativa.class);
    when(outraPergunta.getId()).thenReturn(5);

    OpcaoEtapa opcao = mock(OpcaoEtapa.class);
    when(opcao.getEtapa()).thenReturn(outraPergunta);

    when(respostaEducativaRepository.existsBySessao_IdAndEtapa_Id(10, 2)).thenReturn(false);
    when(opcaoEtapaRepository.findById(4)).thenReturn(Optional.of(opcao));

    assertThrows(
        IllegalArgumentException.class,
        () ->
            service.registrarResposta(
                10, new RegistrarRespostaEducativaRequest(2, 4), authentication));

    verify(respostaEducativaRepository, never()).save(any());
  }

  @Test
  void deveAvancarMensagemParaProximaEtapa() {
    prepararBuscaSessao();
    configurarMensagem();
    configurarPergunta();
    sessao.definirEtapaAtual(mensagem);

    when(etapaEducativaRepository.findByIdAndConteudo_Id(2, 1)).thenReturn(Optional.of(pergunta));
    when(opcaoEtapaService.listarParaApresentacao(2))
        .thenReturn(List.of(new OpcaoEtapaApresentacaoResponse(4, "Mito")));

    SessaoEducativaResponse response = service.avancarMensagem(10, authentication);

    assertEquals(2, response.etapaAtual().id());
    assertEquals(TipoEtapaEducativa.PERGUNTA, response.etapaAtual().tipo());
    assertEquals(1, response.opcoes().size());
  }

  @Test
  void deveImpedirAvancoQuandoEtapaNaoForMensagem() {
    prepararBuscaSessao();

    assertThrows(IllegalStateException.class, () -> service.avancarMensagem(10, authentication));
  }

  @Test
  void deveImpedirAvancoSemProximaEtapa() {
    prepararBuscaSessao();
    configurarMensagem();
    sessao.definirEtapaAtual(mensagem);
    when(mensagem.getProximaEtapaId()).thenReturn(null);

    assertThrows(IllegalStateException.class, () -> service.avancarMensagem(10, authentication));
  }

  @Test
  void deveImpedirOperacaoSemAutenticacao() {
    when(authentication.isAuthenticated()).thenReturn(false);

    assertThrows(IllegalStateException.class, () -> service.listarMinhasSessoes(authentication));

    verifyNoInteractions(sessaoEducativaRepository);
  }

  @Test
  void deveImpedirOperacaoComIdentificadorAutenticadoInvalido() {
    when(authentication.isAuthenticated()).thenReturn(true);
    when(authentication.getName()).thenReturn("identificador-invalido");

    assertThrows(IllegalStateException.class, () -> service.listarMinhasSessoes(authentication));

    verifyNoInteractions(sessaoEducativaRepository);
  }
}
