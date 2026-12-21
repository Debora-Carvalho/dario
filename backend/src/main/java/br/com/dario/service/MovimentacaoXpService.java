package br.com.dario.service;

import br.com.dario.dto.movimentacaoXP.MovimentacaoXpResponse;
import br.com.dario.dto.movimentacaoXP.ResumoXpResponse;
import br.com.dario.enums.OrigemXp;
import br.com.dario.model.MovimentacaoXp;
import br.com.dario.model.Usuario;
import br.com.dario.repository.MovimentacaoXpRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimentacaoXpService {

  private final MovimentacaoXpRepository movimentacaoXpRepository;

  public MovimentacaoXpService(MovimentacaoXpRepository movimentacaoXpRepository) {
    this.movimentacaoXpRepository = movimentacaoXpRepository;
  }

  @Transactional
  public MovimentacaoXpResponse registrar(
      Usuario usuario, OrigemXp origem, Integer referenciaId, Integer xp) {

    if (usuario == null || usuario.getId() == null) {
      throw new IllegalArgumentException("Usuário inválido para registrar XP.");
    }

    if (origem == null || referenciaId == null) {
      throw new IllegalArgumentException("Origem e referência são obrigatórias.");
    }

    if (xp == null || xp <= 0) {
      throw new IllegalArgumentException("A quantidade de XP deve ser positiva.");
    }

    return movimentacaoXpRepository
        .findByOrigemAndReferenciaId(origem, referenciaId)
        .map(
            existente -> {
              if (!existente.getUsuario().getId().equals(usuario.getId())) {
                throw new IllegalStateException(
                    "Esta referência de XP já está vinculada a outro usuário.");
              }

              if (!existente.isAtivo()) {
                existente.setAtivo(true);
                existente = movimentacaoXpRepository.save(existente);
              }

              return MovimentacaoXpResponse.fromEntity(existente);
            })
        .orElseGet(
            () -> {
              MovimentacaoXp movimentacao = new MovimentacaoXp(usuario, origem, referenciaId, xp);

              MovimentacaoXp salva = movimentacaoXpRepository.save(movimentacao);

              return MovimentacaoXpResponse.fromEntity(salva);
            });
  }

  @Transactional
  public void desativar(Usuario usuario, OrigemXp origem, Integer referenciaId) {

    if (usuario == null || usuario.getId() == null) {
      throw new IllegalArgumentException("Usuário inválido para desativar XP.");
    }

    if (origem == null || referenciaId == null) {
      throw new IllegalArgumentException("Origem e referência são obrigatórias.");
    }

    MovimentacaoXp movimentacao =
        movimentacaoXpRepository
            .findByOrigemAndReferenciaId(origem, referenciaId)
            .orElseThrow(() -> new IllegalStateException("Movimentação de XP não encontrada."));

    if (!movimentacao.getUsuario().getId().equals(usuario.getId())) {
      throw new IllegalStateException("Esta movimentação de XP não pertence ao usuário informado.");
    }

    movimentacao.setAtivo(false);

    movimentacaoXpRepository.save(movimentacao);
  }

  @Transactional(readOnly = true)
  public ResumoXpResponse buscarResumo(UUID usuarioId) {
    Long xpTotal = movimentacaoXpRepository.somarXpPorUsuario(usuarioId);

    return new ResumoXpResponse(xpTotal);
  }

  @Transactional(readOnly = true)
  public List<MovimentacaoXpResponse> buscarHistorico(UUID usuarioId) {
    return movimentacaoXpRepository.findByUsuarioIdOrderByDataRegistroDesc(usuarioId).stream()
        .map(MovimentacaoXpResponse::fromEntity)
        .toList();
  }
}
