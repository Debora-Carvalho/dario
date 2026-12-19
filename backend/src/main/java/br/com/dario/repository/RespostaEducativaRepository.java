package br.com.dario.repository;

import br.com.dario.model.RespostaEducativa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespostaEducativaRepository extends JpaRepository<RespostaEducativa, Integer> {

  List<RespostaEducativa> findBySessao_IdOrderByRespondidaEmAsc(Integer sessaoId);

  boolean existsBySessao_IdAndEtapa_Id(Integer sessaoId, Integer etapaId);

  boolean existsByEtapa_Id(Integer etapaId);

  boolean existsByOpcao_Id(Integer opcaoId);
}
