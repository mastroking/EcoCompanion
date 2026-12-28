package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.GamificationDTO.BadgeDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.ClassificaSfidaEntryDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.FeedEventoDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.SfidaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.SfidaRequestDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.TeamDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.TeamRequestDTO;
import com.example.EcoCompanion.DTO.UtenteDTO.ProfiloDTO;
import com.example.EcoCompanion.service.FeedService;
import com.example.EcoCompanion.service.GamificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Badge (81), sfide (82), team (83) e feed opt-in (84). */
@RestController
@RequestMapping({"/api", "/api/v1"})
@Tag(name = "Gamification", description = "Badge, sfide, team e feed")
public class GamificationController {

  private final GamificationService gamificationService;
  private final FeedService feedService;

  public GamificationController(GamificationService gamificationService, FeedService feedService) {
    this.gamificationService = gamificationService;
    this.feedService = feedService;
  }

  @Operation(summary = "Tutti i badge, con quelli gia' ottenuti evidenziati")
  @GetMapping("/gamification/badge")
  public List<BadgeDTO> badge(Principal principal) {
    return gamificationService.badgeUtente(principal.getName());
  }

  @Operation(summary = "Elenco sfide")
  @GetMapping("/sfide")
  public List<SfidaDTO> sfide(Principal principal) {
    return gamificationService.sfide(principal.getName());
  }

  @Operation(summary = "Crea una sfida e iscriviti automaticamente")
  @PostMapping("/sfide")
  public ResponseEntity<SfidaDTO> creaSfida(
      @Valid @RequestBody SfidaRequestDTO richiesta, Principal principal) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(gamificationService.creaSfida(principal.getName(), richiesta));
  }

  @Operation(summary = "Partecipa a una sfida")
  @PostMapping("/sfide/{id}/partecipa")
  public SfidaDTO partecipa(@PathVariable Long id, Principal principal) {
    return gamificationService.partecipa(principal.getName(), id);
  }

  @Operation(summary = "Classifica di una sfida")
  @GetMapping("/sfide/{id}/classifica")
  public List<ClassificaSfidaEntryDTO> classificaSfida(@PathVariable Long id) {
    return gamificationService.classificaSfida(id);
  }

  @Operation(summary = "Classifica team per punti totali")
  @GetMapping("/team/classifica")
  public List<TeamDTO> classificaTeam() {
    return gamificationService.classificaTeam();
  }

  @Operation(summary = "Unisciti a un team (creato se non esiste)")
  @PutMapping("/team")
  public ProfiloDTO uniscitiTeam(
      @Valid @RequestBody TeamRequestDTO richiesta, Principal principal) {
    return ProfiloDTO.da(
        gamificationService.uniscitiTeam(principal.getName(), richiesta.nomeTeam()));
  }

  @Operation(summary = "Feed attivita' degli utenti che hanno dato il consenso")
  @GetMapping("/feed")
  public List<FeedEventoDTO> feed(@RequestParam(defaultValue = "50") int quanti) {
    return feedService.ultimi(quanti).stream().map(FeedEventoDTO::da).toList();
  }
}
