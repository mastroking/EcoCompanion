package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Evento;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

  List<Evento> findByAttivoTrueAndInizioLessThanEqualAndFineGreaterThanEqual(
      LocalDateTime inizio, LocalDateTime fine);

  List<Evento> findAllByOrderByInizioDesc();
}
