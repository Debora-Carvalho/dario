package br.com.dario.repository;

import br.com.dario.enums.CategoriaEvento;
import br.com.dario.enums.VisibilidadeEvento;
import br.com.dario.model.Evento;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Integer> {

  List<Evento> findByUsuarioId(UUID usuarioId);

  List<Evento> findByUsuarioIdAndAtivoTrue(UUID usuarioId);

  List<Evento> findByVisibilidadeAndAtivoTrue(VisibilidadeEvento visibilidade);

  List<Evento> findByUsuarioIdAndAtivoTrueAndDataBetween(
      UUID usuarioId, LocalDate inicio, LocalDate fim);

  List<Evento> findByUsuarioIdAndAtivoTrueAndCategoria(UUID usuarioId, CategoriaEvento categoria);

  List<Evento> findByVisibilidadeAndAtivoTrueAndDataBetween(
      VisibilidadeEvento visibilidade, LocalDate inicio, LocalDate fim);

  List<Evento> findByUsuarioIdAndAtivoTrueAndCategoriaAndDataBetween(
      UUID usuarioId, CategoriaEvento categoria, LocalDate inicio, LocalDate fim);
}
