package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.CausaDonazione;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CausaDonazioneRepository extends JpaRepository<CausaDonazione, Long> {

  List<CausaDonazione> findByAttivaTrueOrderByNomeAsc();
}
