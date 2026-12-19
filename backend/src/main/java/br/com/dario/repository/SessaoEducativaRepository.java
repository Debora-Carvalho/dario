package br.com.dario.repository;

import br.com.dario.model.SessaoEducativa;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoEducativaRepository extends JpaRepository<SessaoEducativa, Integer> {

  List<SessaoEducativa> findByUsuario_IdOrderByIniciadaEmDesc(UUID usuarioId);

  List<SessaoEducativa> findByUsuario_IdAndConteudo_IdOrderByIniciadaEmDesc(
      UUID usuarioId, Integer conteudoId);

  Optional<SessaoEducativa> findByIdAndUsuario_Id(Integer id, UUID usuarioId);

  boolean existsByUsuario_IdAndConteudo_IdAndXpConcedidoTrue(UUID usuarioId, Integer conteudoId);

  boolean existsByEtapaAtual_Id(Integer etapaId);
}
