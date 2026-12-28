package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.PartecipazioneSfida;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartecipazioneSfidaRepository extends JpaRepository<PartecipazioneSfida, Long> {

  @EntityGraph(attributePaths = "utente")
  List<PartecipazioneSfida> findBySfidaId(Long sfidaId);

  boolean existsBySfidaIdAndUtenteUsername(Long sfidaId, String username);

  long countBySfidaId(Long sfidaId);
}
