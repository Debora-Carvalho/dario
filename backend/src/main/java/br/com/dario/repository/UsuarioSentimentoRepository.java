package br.com.dario.repository;

import br.com.dario.model.UsuarioSentimento;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioSentimentoRepository extends JpaRepository<UsuarioSentimento, Integer> {

  Optional<UsuarioSentimento> findByUsuarioIdAndDataRegistro(
      UUID usuarioId, LocalDate dataRegistro);

  List<UsuarioSentimento> findByUsuarioIdAndDataRegistroBetweenOrderByDataRegistroAsc(
      UUID usuarioId, LocalDate inicio, LocalDate fim);
}
