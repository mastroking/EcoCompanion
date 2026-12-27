package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.Riscatto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiscattoRepository extends JpaRepository<Riscatto, Long> {
    List<Riscatto> findByUtenteUsernameOrderByTimestampDesc(String username);
}
