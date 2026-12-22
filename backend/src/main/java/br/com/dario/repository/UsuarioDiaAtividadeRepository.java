package br.com.dario.repository;

import br.com.dario.model.UsuarioDiaAtividade;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioDiaAtividadeRepository extends JpaRepository<UsuarioDiaAtividade, Integer> {

  List<UsuarioDiaAtividade> findByUsuarioIdAndDataAtividadeLessThanEqualOrderByDataAtividadeDesc(
      UUID usuarioId, LocalDate dataReferencia);

  @Modifying
  @Query(
      value =
          """
          INSERT INTO usuario_dia_atividade (usuario_id, data_atividade)
          VALUES (:usuarioId, :dataAtividade)
          ON CONFLICT (usuario_id, data_atividade) DO NOTHING
          """,
      nativeQuery = true)
  int registrarDiaAtivo(
      @Param("usuarioId") UUID usuarioId, @Param("dataAtividade") LocalDate dataAtividade);
}
