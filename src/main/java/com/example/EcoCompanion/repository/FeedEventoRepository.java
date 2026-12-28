package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.FeedEvento;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedEventoRepository extends JpaRepository<FeedEvento, Long> {

  /** Solo eventi di utenti che hanno ancora il consenso attivo (voce 84). */
  @EntityGraph(attributePaths = "utente")
  List<FeedEvento> findByUtenteFeedOptInTrueOrderByTimestampDesc(Pageable pageable);
}
