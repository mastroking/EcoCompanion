package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.RefreshToken;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

  @EntityGraph(attributePaths = "utente")
  Optional<RefreshToken> findByTokenHash(String tokenHash);

  @Modifying
  @Query("update RefreshToken r set r.revocato = true where r.utente.id = :utenteId")
  int revocaTuttiPerUtente(@Param("utenteId") Long utenteId);

  @Modifying
  @Query("delete from RefreshToken r where r.scadenza < :adesso")
  int eliminaScaduti(@Param("adesso") LocalDateTime adesso);
}
