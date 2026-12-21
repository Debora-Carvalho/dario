package br.com.dario.service;

import br.com.dario.dto.atividadefisica.AtividadeFisicaResponse;
import br.com.dario.dto.atividadefisica.RegistrarAtividadeFisicaRequest;
import br.com.dario.enums.OrigemXp;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.AtividadeFisica;
import br.com.dario.model.Exercicio;
import br.com.dario.model.Usuario;
import br.com.dario.repository.AtividadeFisicaRepository;
import br.com.dario.repository.ExercicioRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtividadeFisicaService {

  private static final int XP_POR_EXECUCAO = 25;
  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  private final AtividadeFisicaRepository atividadeFisicaRepository;
  private final UsuarioRepository usuarioRepository;
  private final ExercicioRepository exercicioRepository;
  private final MovimentacaoXpService movimentacaoXpService;
  private final UsuarioDiaAtividadeService usuarioDiaAtividadeService;

  public AtividadeFisicaService(
      AtividadeFisicaRepository atividadeFisicaRepository,
      UsuarioRepository usuarioRepository,
      ExercicioRepository exercicioRepository,
      MovimentacaoXpService movimentacaoXpService,
      UsuarioDiaAtividadeService usuarioDiaAtividadeService) {
    this.atividadeFisicaRepository = atividadeFisicaRepository;
    this.usuarioRepository = usuarioRepository;
    this.exercicioRepository = exercicioRepository;
    this.movimentacaoXpService = movimentacaoXpService;
    this.usuarioDiaAtividadeService = usuarioDiaAtividadeService;
  }

  @Transactional
  public AtividadeFisicaResponse registrar(
      UUID usuarioId, RegistrarAtividadeFisicaRequest request) {

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    Exercicio exercicio =
        exercicioRepository
            .findByIdAndAtivoTrue(request.exercicioId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Exercício não encontrado."));

    boolean publico = "PUBLICO".equals(exercicio.getVisibilidade());

    boolean proprietario =
        exercicio.getUsuario() != null && exercicio.getUsuario().getId().equals(usuarioId);

    if (!publico && !proprietario) {
      throw new RecursoNaoEncontradoException("Exercício não encontrado.");
    }

    OffsetDateTime dataRegistro = OffsetDateTime.now(FUSO_HORARIO);

    AtividadeFisica atividade =
        new AtividadeFisica(usuario, exercicio, exercicio.getDuracaoMinutos(), dataRegistro);

    atividade = atividadeFisicaRepository.save(atividade);

    movimentacaoXpService.registrar(
        usuario, OrigemXp.EXERCICIO, atividade.getId(), XP_POR_EXECUCAO);

    usuarioDiaAtividadeService.registrarDiaAtivo(usuarioId);

    return toResponse(atividade);
  }

  @Transactional(readOnly = true)
  public List<AtividadeFisicaResponse> listar(UUID usuarioId) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }

    return atividadeFisicaRepository.findByUsuarioIdOrderByDataRegistroDesc(usuarioId).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public AtividadeFisicaResponse buscarPorId(Integer id, UUID usuarioId) {
    AtividadeFisica atividade =
        atividadeFisicaRepository
            .findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(
                () -> new RecursoNaoEncontradoException("Atividade física não encontrada."));

    return toResponse(atividade);
  }

  private AtividadeFisicaResponse toResponse(AtividadeFisica atividade) {
    Exercicio exercicio = atividade.getExercicio();

    return new AtividadeFisicaResponse(
        atividade.getId(),
        exercicio.getId(),
        exercicio.getNome(),
        exercicio.getCategoria(),
        atividade.getDuracaoMinutos(),
        atividade.getDataRegistro(),
        XP_POR_EXECUCAO);
  }
}
