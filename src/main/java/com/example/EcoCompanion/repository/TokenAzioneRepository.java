package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.TokenAzione;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenAzioneRepository extends JpaRepository<TokenAzione, Long> {

  @EntityGraph(attributePaths = "utente")
  Optional<TokenAzione> findByTokenHash(String tokenHash);
}
