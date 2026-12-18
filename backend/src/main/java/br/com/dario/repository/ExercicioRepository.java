package br.com.dario.repository;

import br.com.dario.model.Exercicio;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExercicioRepository extends JpaRepository<Exercicio, Integer> {

  List<Exercicio> findByAtivoTrue();

  List<Exercicio> findByUsuarioIdAndAtivoTrue(UUID usuarioId);

  List<Exercicio> findByUsuarioIsNullAndAtivoTrue();

  List<Exercicio> findByVisibilidadeAndAtivoTrue(String visibilidade);

  List<Exercicio> findByUsuarioIsNullOrVisibilidadeAndAtivoTrue(String visibilidade);

  Optional<Exercicio> findByIdAndAtivoTrue(Integer id);

  Optional<Exercicio> findByIdAndUsuarioIdAndAtivoTrue(Integer id, UUID usuarioId);

  List<Exercicio> findByUsuarioId(UUID usuarioId);
}
