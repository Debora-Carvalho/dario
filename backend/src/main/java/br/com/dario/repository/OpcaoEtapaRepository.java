package br.com.dario.repository;

import br.com.dario.model.OpcaoEtapa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpcaoEtapaRepository extends JpaRepository<OpcaoEtapa, Integer> {

  List<OpcaoEtapa> findByEtapa_IdOrderByIdAsc(Integer etapaId);

  boolean existsByEtapa_Id(Integer etapaId);

  boolean existsByProximaEtapaId(Integer proximaEtapaId);

  boolean existsById(Integer id);
}
