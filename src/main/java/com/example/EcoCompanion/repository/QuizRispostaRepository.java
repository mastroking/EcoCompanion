package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.QuizRisposta;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRispostaRepository extends JpaRepository<QuizRisposta, Long> {

  Optional<QuizRisposta> findByUtenteUsernameAndData(String username, LocalDate data);

  long countByUtenteUsernameAndCorrettaTrue(String username);
}
