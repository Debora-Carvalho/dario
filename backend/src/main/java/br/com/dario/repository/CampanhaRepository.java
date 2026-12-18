package br.com.dario.repository;

import br.com.dario.model.Campanha;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CampanhaRepository extends JpaRepository<Campanha, Integer> {

  List<Campanha> findByAtivaTrue();

  List<Campanha> findByAtivaTrueAndCategoria(String categoria);

  List<Campanha>
      findByAtivaTrueAndRecorrenteFalseAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
          LocalDate fim, LocalDate inicio);

  List<Campanha> findByAtivaTrueAndRecorrenteTrue();
}
