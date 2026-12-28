package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Riscatto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiscattoRepository extends JpaRepository<Riscatto, Long> {

  @EntityGraph(attributePaths = {"premio", "utente"})
  List<Riscatto> findByUtenteUsernameOrderByTimestampDesc(String username);

  @EntityGraph(attributePaths = {"premio", "utente"})
  Page<Riscatto> findAllByOrderByTimestampDesc(Pageable pageable);

  @EntityGraph(attributePaths = {"premio", "utente"})
  Optional<Riscatto> findByIdAndUtenteUsername(Long id, String username);

  boolean existsByCodice(String codice);

  long countByUtenteUsername(String username);

  List<Riscatto> findByStatoAndScadenzaRitiroBefore(String stato, LocalDateTime adesso);
}
