package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Badge;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgeRepository extends JpaRepository<Badge, Long> {

  Optional<Badge> findByCodice(String codice);
}
