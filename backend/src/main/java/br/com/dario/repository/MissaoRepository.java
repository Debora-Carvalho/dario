package br.com.dario.repository;

import br.com.dario.enums.CategoriaMissao;
import br.com.dario.model.Missao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissaoRepository extends JpaRepository<Missao, Integer> {

  List<Missao> findByDisponivelTrue();

  List<Missao> findByCategoria(CategoriaMissao categoria);

  List<Missao> findByCategoriaAndDisponivelTrue(CategoriaMissao categoria);
}
