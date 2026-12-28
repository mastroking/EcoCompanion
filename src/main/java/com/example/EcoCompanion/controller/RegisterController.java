package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.RegistrationRequestDTO;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.service.AuthService;
import com.example.EcoCompanion.service.UtenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Registrazione nuovi utenti, con codice invito facoltativo e verifica email (14, 90). */
@RestController
@RequestMapping({"/api", "/api/v1"})
@Tag(name = "Registrazione", description = "Creazione account")
public class RegisterController {

  private static final Logger log = LoggerFactory.getLogger(RegisterController.class);

  private final UtenteService utenteService;
  private final AuthService authService;

  public RegisterController(UtenteService utenteService, AuthService authService) {
    this.utenteService = utenteService;
    this.authService = authService;
  }

  @Operation(
      summary = "Registra un nuovo utente",
      description =
          "Validazione in italiano; codiceInvito facoltativo per il bonus invito. "
              + "Dopo la registrazione parte l'email di verifica.")
  @PostMapping("/register")
  public ResponseEntity<Map<String, String>> registerUser(
      @Valid @RequestBody RegistrationRequestDTO registrationDTO) {
    Utente nuovoUtente = utenteService.registraNuovoUtente(registrationDTO);
    try {
      authService.inviaVerificaEmail(nuovoUtente);
    } catch (RuntimeException e) {
      // La registrazione resta valida anche se l'email di verifica fallisce:
      // l'utente puo' chiedere un reinvio.
      log.warn("Email di verifica non inviata per {}", nuovoUtente.getUsername(), e);
    }
    log.info("Utente registrato: {}", nuovoUtente.getUsername());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            Map.of(
                "message", "Registrazione completata con successo!",
                "username", nuovoUtente.getUsername()));
  }
}
