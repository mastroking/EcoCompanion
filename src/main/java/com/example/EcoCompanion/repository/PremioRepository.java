package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Premio;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PremioRepository extends JpaRepository<Premio, Long> {

  List<Premio> findByAttivoTrueAndDisponibilitaGreaterThan(Integer disponibilita);

  List<Premio> findByAttivoTrueOrderByCostoPuntiAsc();

  /**
   * Decrementa lo stock in modo atomico (voce 32): riesce solo se il premio e' attivo, ha stock ed
   * e' nel periodo di validita'. Ritorna 1 se riuscito, 0 altrimenti.
   */
  @Modifying
  @Query(
      "update Premio p set p.disponibilita = p.disponibilita - 1, p.version = p.version + 1 "
          + "where p.id = :id and p.attivo = true and p.disponibilita > 0 "
          + "and (p.validoDa is null or p.validoDa <= :adesso) "
          + "and (p.validoA is null or p.validoA >= :adesso)")
  int decrementaStock(@Param("id") Long id, @Param("adesso") LocalDateTime adesso);
}
