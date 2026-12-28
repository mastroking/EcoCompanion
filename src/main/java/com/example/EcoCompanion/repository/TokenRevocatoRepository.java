package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.TokenRevocato;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRevocatoRepository extends JpaRepository<TokenRevocato, Long> {

  boolean existsByJti(String jti);

  @Modifying
  @Query("delete from TokenRevocato t where t.scadenza < :adesso")
  int eliminaScaduti(@Param("adesso") LocalDateTime adesso);
}
