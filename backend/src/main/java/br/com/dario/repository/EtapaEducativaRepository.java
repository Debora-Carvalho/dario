package br.com.dario.repository;

import br.com.dario.model.EtapaEducativa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtapaEducativaRepository extends JpaRepository<EtapaEducativa, Integer> {

  List<EtapaEducativa> findByConteudo_IdOrderByOrdemAsc(Integer conteudoId);

  Optional<EtapaEducativa> findFirstByConteudo_IdOrderByOrdemAsc(Integer conteudoId);

  Optional<EtapaEducativa> findByIdAndConteudo_Id(Integer id, Integer conteudoId);

  boolean existsByConteudo_IdAndOrdem(Integer conteudoId, Integer ordem);

  boolean existsByConteudo_IdAndOrdemAndIdNot(Integer conteudoId, Integer ordem, Integer id);

  boolean existsByProximaEtapaId(Integer proximaEtapaId);
}
