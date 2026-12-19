package br.com.dario.repository;

import br.com.dario.enums.CategoriaMissao;
import br.com.dario.model.Missao;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MissaoRepository extends JpaRepository<Missao, Integer> {

  List<Missao> findByDisponivelTrue();

  List<Missao> findByCategoria(CategoriaMissao categoria);

  List<Missao> findByCategoriaAndDisponivelTrue(CategoriaMissao categoria);

  @Query(
      """
      SELECT m FROM Missao m
      WHERE m.usuario IS NULL OR m.usuario.id = :usuarioId
      """)
  List<Missao> buscarVisiveisParaUsuario(@Param("usuarioId") UUID usuarioId);

  @Query(
      """
      SELECT m FROM Missao m
      WHERE m.categoria = :categoria
        AND m.disponivel = true
        AND (m.usuario IS NULL OR m.usuario.id = :usuarioId)
      """)
  List<Missao> buscarDisponiveisPorCategoriaEUsuario(
      @Param("categoria") CategoriaMissao categoria, @Param("usuarioId") UUID usuarioId);
}
