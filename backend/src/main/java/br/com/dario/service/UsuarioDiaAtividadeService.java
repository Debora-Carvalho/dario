package br.com.dario.service;

import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.repository.UsuarioDiaAtividadeRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioDiaAtividadeService {

  private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

  private final UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository;
  private final UsuarioRepository usuarioRepository;

  public UsuarioDiaAtividadeService(
      UsuarioDiaAtividadeRepository usuarioDiaAtividadeRepository,
      UsuarioRepository usuarioRepository) {
    this.usuarioDiaAtividadeRepository = usuarioDiaAtividadeRepository;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public void registrarDiaAtivo(UUID usuarioId) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }

    LocalDate dataAtividade = LocalDate.now(FUSO_HORARIO);

    usuarioDiaAtividadeRepository.registrarDiaAtivo(usuarioId, dataAtividade);
  }

  @Transactional
  public void registrarDiaAtivo(UUID usuarioId, LocalDate dataAtividade) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }

    usuarioDiaAtividadeRepository.registrarDiaAtivo(usuarioId, dataAtividade);
  }
}
