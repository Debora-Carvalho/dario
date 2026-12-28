package br.com.dario.service;

import br.com.dario.dto.home.ResumoHomeResponse;
import br.com.dario.enums.StatusMissao;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.repository.UsuarioDiaAtividadeRepository;
import br.com.dario.repository.UsuarioMissaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ResumoHomeService {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  private final UsuarioRepository usuarioRepository;
  private final UsuarioMissaoRepository usuarioMissaoRepository;
  private final UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository;
  private final MovimentacaoXpService movimentacaoXpService;

  public ResumoHomeService(
      UsuarioRepository usuarioRepository,
      UsuarioMissaoRepository usuarioMissaoRepository,
      UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository,
      MovimentacaoXpService movimentacaoXpService) {
    this.usuarioRepository = usuarioRepository;
    this.usuarioMissaoRepository = usuarioMissaoRepository;
    this.usuarioDiaAtividadeRepository = usuarioDiaAtividadeRepository;
    this.movimentacaoXpService = movimentacaoXpService;
  }

  @Cacheable(cacheNames = "resumo-home", key = "#usuarioId")
  public ResumoHomeResponse buscarResumo(UUID usuarioId) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }

    Long xpTotal = movimentacaoXpService.buscarResumo(usuarioId).xpTotal();
    long missoesConcluidas =
        usuarioMissaoRepository.countByUsuarioIdAndStatus(usuarioId, StatusMissao.CONCLUIDA);
    LocalDate hoje = LocalDate.now(FUSO_HORARIO);
    List<LocalDate> diasAtivos =
        usuarioDiaAtividadeRepository
            .findByUsuarioIdAndDataAtividadeLessThanEqualOrderByDataAtividadeDesc(usuarioId, hoje)
            .stream()
            .map(dia -> dia.getDataAtividade())
            .toList();

    return new ResumoHomeResponse(
        xpTotal, missoesConcluidas, diasAtivos.size(), calcularSequenciaAtual(diasAtivos, hoje));
  }

  static int calcularSequenciaAtual(List<LocalDate> diasAtivosDesc, LocalDate hoje) {
    if (diasAtivosDesc.isEmpty()) {
      return 0;
    }

    LocalDate diaMaisRecente = diasAtivosDesc.get(0);
    if (diaMaisRecente.isAfter(hoje) || diaMaisRecente.isBefore(hoje.minusDays(1))) {
      return 0;
    }

    int sequencia = 0;
    LocalDate proximoDiaEsperado = diaMaisRecente;

    for (LocalDate diaAtivo : diasAtivosDesc) {
      if (diaAtivo.equals(proximoDiaEsperado)) {
        sequencia++;
        proximoDiaEsperado = proximoDiaEsperado.minusDays(1);
      } else if (diaAtivo.isBefore(proximoDiaEsperado)) {
        break;
      }
    }

    return sequencia;
  }
}
