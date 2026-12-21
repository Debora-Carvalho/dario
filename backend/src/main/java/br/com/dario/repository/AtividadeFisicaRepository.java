package br.com.dario.repository;

import br.com.dario.model.AtividadeFisica;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtividadeFisicaRepository extends JpaRepository<AtividadeFisica, Integer> {

  List<AtividadeFisica> findByUsuarioIdOrderByDataRegistroDesc(UUID usuarioId);

  Optional<AtividadeFisica> findByIdAndUsuarioId(Integer id, UUID usuarioId);
}
