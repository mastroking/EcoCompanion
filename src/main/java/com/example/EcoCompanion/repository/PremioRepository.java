package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Premio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PremioRepository extends JpaRepository<Premio, Long> {
    List<Premio> findByAttivoTrueAndDisponibilitaGreaterThan(Integer disponibilita);
}
