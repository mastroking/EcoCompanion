package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.model.Utente;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollutionRepository extends JpaRepository<PollutionData, Long> {

  List<PollutionData> findByUtenteUsername(String username);

  List<PollutionData> findByUtenteUsernameOrderByTimestampAsc(String username);

  Page<PollutionData> findByUtenteUsernameOrderByTimestampDesc(String username, Pageable pageable);

  List<PollutionData> findByUtente(Utente utente);
}
