package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.MovimentoPunti;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentoPuntiRepository extends JpaRepository<MovimentoPunti, Long> {

  Page<MovimentoPunti> findByUtenteUsernameOrderByTimestampDesc(String username, Pageable pageable);

  List<MovimentoPunti> findByUtenteUsernameOrderByTimestampDesc(String username);

  boolean existsByUtenteUsername(String username);

  /** Somma dei punti guadagnati (positivi) in un intervallo: tetto giornaliero e obiettivi. */
  @Query(
      "select coalesce(sum(m.punti), 0) from MovimentoPunti m "
          + "where m.utente.username = :username and m.punti > 0 "
          + "and m.timestamp >= :da and m.timestamp < :a")
  long sommaGuadagni(
      @Param("username") String username,
      @Param("da") LocalDateTime da,
      @Param("a") LocalDateTime a);

  /** Punti scaduti da scalare (voce 34). */
  List<MovimentoPunti> findByScadenzaPuntiBeforeAndScadenzaProcessataFalseAndPuntiGreaterThan(
      LocalDateTime adesso, int puntiMinimi);

  /** Punti in scadenza entro la data data, da avvisare (voce 34/86). */
  List<MovimentoPunti>
      findByScadenzaPuntiBetweenAndScadenzaProcessataFalseAndAvvisoScadenzaInviatoFalseAndPuntiGreaterThan(
          LocalDateTime da, LocalDateTime a, int puntiMinimi);
}
