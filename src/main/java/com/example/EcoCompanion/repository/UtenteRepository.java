package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.model.Utente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

  Optional<Utente> findByUsername(String username);

  Optional<Utente> findByEmail(String email);

  Optional<Utente> findByCodiceFiscale(String codiceFiscale);

  Optional<Utente> findByCodiceInvito(String codiceInvito);

  List<Utente> findTop10ByOrderByPuntiEcologiciDesc();

  Page<Utente> findAllByOrderByPuntiEcologiciDesc(Pageable pageable);

  List<Utente> findByNomeTeamIsNotNull();

  long countByInvitatoDa(String invitatoDa);

  /**
   * Scala i punti solo se il saldo basta: aggiornamento atomico che evita saldi negativi con
   * richieste concorrenti (voci 58, 63). Ritorna 1 se riuscito, 0 se saldo insufficiente.
   */
  @Modifying
  @Query(
      "update Utente u set u.puntiEcologici = u.puntiEcologici - :costo, "
          + "u.version = u.version + 1 where u.id = :id and u.puntiEcologici >= :costo")
  int decrementaPunti(@Param("id") Long id, @Param("costo") int costo);
}
