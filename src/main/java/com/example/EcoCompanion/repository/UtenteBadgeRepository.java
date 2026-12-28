package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.UtenteBadge;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtenteBadgeRepository extends JpaRepository<UtenteBadge, Long> {

  @EntityGraph(attributePaths = "badge")
  List<UtenteBadge> findByUtenteUsername(String username);

  boolean existsByUtenteIdAndBadgeId(Long utenteId, Long badgeId);
}
