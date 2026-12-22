package br.com.dario.repository;

import br.com.dario.enums.StatusMissao;
import br.com.dario.model.UsuarioMissao;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioMissaoRepository extends JpaRepository<UsuarioMissao, Integer> {

  List<UsuarioMissao> findByUsuarioIdAndDataAtribuicao(UUID usuarioId, LocalDate dataAtribuicao);

  Optional<UsuarioMissao> findByUsuarioIdAndMissaoIdAndDataAtribuicao(
      UUID usuarioId, Integer missaoId, LocalDate dataAtribuicao);

  Optional<UsuarioMissao> findByIdAndUsuarioId(Integer id, UUID usuarioId);

  boolean existsByUsuarioIdAndDataAtribuicaoAndMissaoId(
      UUID usuarioId, LocalDate dataAtribuicao, Integer missaoId);

  List<UsuarioMissao> findByUsuarioId(UUID usuarioId);

  long countByUsuarioIdAndStatus(UUID usuarioId, StatusMissao status);
}
