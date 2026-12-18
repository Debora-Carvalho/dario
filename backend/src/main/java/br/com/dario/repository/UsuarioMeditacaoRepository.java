package br.com.dario.repository;

import br.com.dario.model.UsuarioMeditacao;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioMeditacaoRepository extends JpaRepository<UsuarioMeditacao, Integer> {

  List<UsuarioMeditacao> findByUsuarioId(UUID usuarioId);

  List<UsuarioMeditacao> findByUsuarioIdAndDataRealizacao(UUID usuarioId, LocalDate dataRealizacao);

  List<UsuarioMeditacao> findByUsuarioIdAndDataRealizacaoBetween(
      UUID usuarioId, LocalDate inicio, LocalDate fim);

  long countByUsuarioId(UUID usuarioId);

  long countByMeditacaoId(Integer meditacaoId);
}
