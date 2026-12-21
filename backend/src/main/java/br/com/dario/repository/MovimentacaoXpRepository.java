package br.com.dario.repository;

import br.com.dario.enums.OrigemXp;
import br.com.dario.model.MovimentacaoXp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentacaoXpRepository extends JpaRepository<MovimentacaoXp, Integer> {

  Optional<MovimentacaoXp> findByOrigemAndReferenciaId(OrigemXp origem, Integer referenciaId);

  List<MovimentacaoXp> findByUsuarioIdOrderByDataRegistroDesc(UUID usuarioId);

  @Query(
      """
      SELECT COALESCE(SUM(m.xp), 0)
      FROM MovimentacaoXp m
      WHERE m.usuario.id = :usuarioId
      AND m.ativo = true
      """)
  Long somarXpPorUsuario(@Param("usuarioId") UUID usuarioId);
}
