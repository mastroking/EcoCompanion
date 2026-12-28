package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.GamificationDTO.InvitoDTO;
import com.example.EcoCompanion.DTO.UtenteDTO.ProfiloDTO;
import com.example.EcoCompanion.DTO.UtenteDTO.ProfiloUpdateDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.service.GamificationService;
import com.example.EcoCompanion.service.UtenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Profilo utente (42) e programma inviti (90). */
@RestController
@RequestMapping({"/api", "/api/v1"})
@Tag(name = "Profilo", description = "Profilo utente e inviti")
public class ProfiloController {

  private final UtenteService utenteService;
  private final UtenteRepository utenteRepository;
  private final GamificationService gamificationService;
  private final EcoProperties properties;

  public ProfiloController(
      UtenteService utenteService,
      UtenteRepository utenteRepository,
      GamificationService gamificationService,
      EcoProperties properties) {
    this.utenteService = utenteService;
    this.utenteRepository = utenteRepository;
    this.gamificationService = gamificationService;
    this.properties = properties;
  }

  @Operation(summary = "Il tuo profilo: saldo, livello, streak, team, consenso feed")
  @GetMapping("/profilo")
  public ProfiloDTO profilo(Principal principal) {
    return ProfiloDTO.da(utenteService.trovaPerUsername(principal.getName()));
  }

  @Operation(
      summary = "Aggiorna profilo",
      description = "Campi facoltativi: urlAvatar, feedOptIn, nomeTeam")
  @PutMapping("/profilo")
  @Transactional
  public ProfiloDTO aggiornaProfilo(
      @Valid @RequestBody ProfiloUpdateDTO richiesta, Principal principal) {
    Utente utente = utenteService.trovaPerUsername(principal.getName());
    if (richiesta.urlAvatar() != null) {
      utente.setUrlAvatar(richiesta.urlAvatar());
    }
    if (richiesta.feedOptIn() != null) {
      utente.setFeedOptIn(richiesta.feedOptIn());
    }
    utenteRepository.save(utente);
    if (richiesta.nomeTeam() != null && !richiesta.nomeTeam().isBlank()) {
      utente = gamificationService.uniscitiTeam(principal.getName(), richiesta.nomeTeam());
    }
    return ProfiloDTO.da(utente);
  }

  @Operation(summary = "Il tuo codice invito, link di registrazione e amici invitati")
  @GetMapping("/inviti/mio-codice")
  public InvitoDTO mioCodiceInvito(Principal principal) {
    Utente utente = utenteService.trovaPerUsername(principal.getName());
    String link =
        properties.getMail().getBaseUrl() + "/Register.html?invito=" + utente.getCodiceInvito();
    return new InvitoDTO(
        utente.getCodiceInvito(),
        link,
        properties.getInviti().getPuntiInvito(),
        utenteRepository.countByInvitatoDa(principal.getName()));
  }
}
