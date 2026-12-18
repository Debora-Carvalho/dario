package br.com.dario.repository;

import br.com.dario.model.Meditacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MeditacaoRepository extends JpaRepository<Meditacao, Integer> {

  List<Meditacao> findByAtivaTrue();
}
