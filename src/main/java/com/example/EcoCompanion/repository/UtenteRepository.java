package com.example.EcoCompanion.repository;


import com.example.EcoCompanion.model.Utente;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Optional<Utente> findByUsername(String username);

    Optional<Utente> findByEmail(String email);
    Optional<Utente> findByCodiceFiscale(String codiceFiscale);

    List<Utente> findTop10ByOrderByPuntiEcologiciDesc();
}