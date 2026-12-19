package br.com.dario.repository;

import br.com.dario.model.ConteudoEducativo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConteudoEducativoRepository extends JpaRepository<ConteudoEducativo, Integer> {

  List<ConteudoEducativo> findByDisponivelTrueOrderByTituloAsc();
}
