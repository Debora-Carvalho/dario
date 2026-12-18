package br.com.dario.service;

import br.com.dario.dto.usuarioMeditacao.UsuarioMeditacaoResponse;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Meditacao;
import br.com.dario.model.Usuario;
import br.com.dario.model.UsuarioMeditacao;
import br.com.dario.repository.MeditacaoRepository;
import br.com.dario.repository.UsuarioMeditacaoRepository;
import br.com.dario.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioMeditacaoService {

  private final UsuarioMeditacaoRepository usuarioMeditacaoRepository;
  private final MeditacaoRepository meditacaoRepository;
  private final UsuarioRepository usuarioRepository;

  public UsuarioMeditacaoService(
      UsuarioMeditacaoRepository usuarioMeditacaoRepository,
      MeditacaoRepository meditacaoRepository,
      UsuarioRepository usuarioRepository) {

    this.usuarioMeditacaoRepository = usuarioMeditacaoRepository;
    this.meditacaoRepository = meditacaoRepository;
    this.usuarioRepository = usuarioRepository;
  }

  @Transactional
  public UsuarioMeditacaoResponse registrar(UUID usuarioId, Integer meditacaoId) {

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

    Meditacao meditacao =
        meditacaoRepository
            .findById(meditacaoId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Meditação não encontrada."));

    if (!Boolean.TRUE.equals(meditacao.getAtiva())) {
      throw new IllegalArgumentException("Não é possível registrar uma meditação inativa.");
    }

    UsuarioMeditacao realizacao = new UsuarioMeditacao();
    realizacao.setUsuario(usuario);
    realizacao.setMeditacao(meditacao);

    UsuarioMeditacao salva = usuarioMeditacaoRepository.save(realizacao);

    return toResponse(salva);
  }

  @Transactional(readOnly = true)
  public List<UsuarioMeditacaoResponse> listarHistorico(UUID usuarioId) {

    validarUsuario(usuarioId);

    return usuarioMeditacaoRepository.findByUsuarioId(usuarioId).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<UsuarioMeditacaoResponse> listarPorData(UUID usuarioId, LocalDate data) {

    validarUsuario(usuarioId);

    return usuarioMeditacaoRepository.findByUsuarioIdAndDataRealizacao(usuarioId, data).stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<UsuarioMeditacaoResponse> listarPorPeriodo(
      UUID usuarioId, LocalDate inicio, LocalDate fim) {

    validarUsuario(usuarioId);

    if (inicio == null || fim == null || inicio.isAfter(fim)) {
      throw new IllegalArgumentException("O período informado é inválido.");
    }

    return usuarioMeditacaoRepository
        .findByUsuarioIdAndDataRealizacaoBetween(usuarioId, inicio, fim)
        .stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public long contarRealizacoes(UUID usuarioId) {
    validarUsuario(usuarioId);
    return usuarioMeditacaoRepository.countByUsuarioId(usuarioId);
  }

  private void validarUsuario(UUID usuarioId) {
    if (!usuarioRepository.existsById(usuarioId)) {
      throw new RecursoNaoEncontradoException("Usuário não encontrado.");
    }
  }

  private UsuarioMeditacaoResponse toResponse(UsuarioMeditacao realizacao) {

    Meditacao meditacao = realizacao.getMeditacao();

    return new UsuarioMeditacaoResponse(
        realizacao.getId(),
        meditacao.getId(),
        meditacao.getTitulo(),
        meditacao.getDuracaoMinutos(),
        realizacao.getDataRealizacao());
  }
}
