package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.GamificationDTO.QuizDomandaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.QuizEsitoDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.QuizRispostaRequestDTO;
import com.example.EcoCompanion.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Quiz ambientale giornaliero (voce 87). */
@RestController
@RequestMapping({"/api/quiz", "/api/v1/quiz"})
@Tag(name = "Quiz", description = "Quiz educativo giornaliero")
public class QuizController {

  private final QuizService quizService;

  public QuizController(QuizService quizService) {
    this.quizService = quizService;
  }

  @Operation(summary = "Domanda del giorno (senza la soluzione)")
  @GetMapping("/domanda")
  public QuizDomandaDTO domanda(Principal principal) {
    return quizService.domandaDelGiorno(principal.getName());
  }

  @Operation(summary = "Rispondi: una volta al giorno, punti se corretta")
  @PostMapping("/rispondi")
  public QuizEsitoDTO rispondi(
      @Valid @RequestBody QuizRispostaRequestDTO richiesta, Principal principal) {
    return quizService.rispondi(
        principal.getName(), richiesta.domandaId(), richiesta.indiceRisposta());
  }
}
