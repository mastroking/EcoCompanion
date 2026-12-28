package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.AdminDTO.AuditDTO;
import com.example.EcoCompanion.DTO.AdminDTO.RiscattoAdminDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.EventoDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.EventoRequestDTO;
import com.example.EcoCompanion.DTO.PremioDTO.PremioCatalogoDTO;
import com.example.EcoCompanion.DTO.PremioDTO.PremioRequestDTO;
import com.example.EcoCompanion.DTO.PremioDTO.StatoRiscattoRequestDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PaginaDTO;
import com.example.EcoCompanion.entity.Evento;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.repository.AuditLogRepository;
import com.example.EcoCompanion.repository.EventoRepository;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Area amministrazione (solo ruolo ADMIN, voce 17): CRUD premi, stato riscatti, audit log (20) ed
 * eventi a punti moltiplicati (88).
 */
@RestController
@RequestMapping({"/api/admin", "/api/v1/admin"})
@Tag(name = "Admin", description = "Gestione premi, riscatti, eventi e audit (solo ADMIN)")
public class AdminController {

  private static final Set<String> STATI_VALIDI =
      Set.of(
          Riscatto.STATO_IN_ATTESA,
          Riscatto.STATO_CONSEGNATO,
          Riscatto.STATO_SCADUTO,
          Riscatto.STATO_ANNULLATO);

  private final PremioRepository premioRepository;
  private final RiscattoRepository riscattoRepository;
  private final AuditLogRepository auditLogRepository;
  private final EventoRepository eventoRepository;
  private final AuditService auditService;

  public AdminController(
      PremioRepository premioRepository,
      RiscattoRepository riscattoRepository,
      AuditLogRepository auditLogRepository,
      EventoRepository eventoRepository,
      AuditService auditService) {
    this.premioRepository = premioRepository;
    this.riscattoRepository = riscattoRepository;
    this.auditLogRepository = auditLogRepository;
    this.eventoRepository = eventoRepository;
    this.auditService = auditService;
  }

  @Operation(summary = "Tutti i premi, anche inattivi/esauriti")
  @GetMapping("/premi")
  public List<PremioCatalogoDTO> premi() {
    return premioRepository.findAll().stream().map(PremioCatalogoDTO::da).toList();
  }

  @Operation(summary = "Crea un premio")
  @PostMapping("/premi")
  @Transactional
  @CacheEvict(value = "catalogo", allEntries = true)
  public ResponseEntity<PremioCatalogoDTO> creaPremio(
      @Valid @RequestBody PremioRequestDTO richiesta, Principal principal) {
    Premio premio = new Premio();
    applica(richiesta, premio);
    Premio salvato = premioRepository.save(premio);
    auditService.registra(principal.getName(), "ADMIN_PREMIO_CREATO", salvato.getNome());
    return ResponseEntity.status(HttpStatus.CREATED).body(PremioCatalogoDTO.da(salvato));
  }

  @Operation(summary = "Modifica un premio")
  @PutMapping("/premi/{id}")
  @Transactional
  @CacheEvict(value = "catalogo", allEntries = true)
  public PremioCatalogoDTO modificaPremio(
      @PathVariable Long id,
      @Valid @RequestBody PremioRequestDTO richiesta,
      Principal principal) {
    Premio premio = trovaPremio(id);
    applica(richiesta, premio);
    Premio salvato = premioRepository.save(premio);
    auditService.registra(principal.getName(), "ADMIN_PREMIO_MODIFICATO", salvato.getNome());
    return PremioCatalogoDTO.da(salvato);
  }

  @Operation(summary = "Disattiva un premio (non viene cancellato: i riscatti lo referenziano)")
  @DeleteMapping("/premi/{id}")
  @Transactional
  @CacheEvict(value = "catalogo", allEntries = true)
  public ResponseEntity<Void> disattivaPremio(@PathVariable Long id, Principal principal) {
    Premio premio = trovaPremio(id);
    premio.setAttivo(false);
    premioRepository.save(premio);
    auditService.registra(principal.getName(), "ADMIN_PREMIO_DISATTIVATO", premio.getNome());
    return ResponseEntity.noContent().build();
  }

  @Operation(summary = "Riscatti di tutti gli utenti, paginati")
  @GetMapping("/riscatti")
  @Transactional(readOnly = true)
  public PaginaDTO<RiscattoAdminDTO> riscatti(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    Page<RiscattoAdminDTO> pagina =
        riscattoRepository
            .findAllByOrderByTimestampDesc(
                PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100))))
            .map(RiscattoAdminDTO::da);
    return PaginaDTO.da(pagina);
  }

  @Operation(
      summary = "Aggiorna lo stato di un riscatto",
      description = "Stati: IN_ATTESA, CONSEGNATO, SCADUTO, ANNULLATO")
  @PatchMapping("/riscatti/{id}/stato")
  @Transactional
  public RiscattoAdminDTO aggiornaStatoRiscatto(
      @PathVariable Long id,
      @Valid @RequestBody StatoRiscattoRequestDTO richiesta,
      Principal principal) {
    String stato = richiesta.stato().trim().toUpperCase();
    if (!STATI_VALIDI.contains(stato)) {
      throw ApiException.validazione(
          "Stato non valido: usa IN_ATTESA, CONSEGNATO, SCADUTO o ANNULLATO");
    }
    Riscatto riscatto =
        riscattoRepository
            .findById(id)
            .orElseThrow(() -> ApiException.nonTrovato("Riscatto non trovato"));
    riscatto.setStato(stato);
    Riscatto salvato = riscattoRepository.save(riscatto);
    auditService.registra(
        principal.getName(), "ADMIN_RISCATTO_STATO", "Riscatto " + id + " -> " + stato);
    return RiscattoAdminDTO.da(salvato);
  }

  @Operation(summary = "Audit log paginato, dal piu' recente")
  @GetMapping("/audit")
  public PaginaDTO<AuditDTO> audit(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    Page<AuditDTO> pagina =
        auditLogRepository
            .findAllByOrderByTimestampDesc(
                PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100))))
            .map(AuditDTO::da);
    return PaginaDTO.da(pagina);
  }

  @Operation(summary = "Crea un evento a punti moltiplicati")
  @PostMapping("/eventi")
  @Transactional
  public ResponseEntity<EventoDTO> creaEvento(
      @Valid @RequestBody EventoRequestDTO richiesta, Principal principal) {
    if (!richiesta.fine().isAfter(richiesta.inizio())) {
      throw ApiException.validazione("La fine dell'evento deve essere dopo l'inizio");
    }
    Evento evento =
        eventoRepository.save(
            new Evento(
                richiesta.nome(),
                richiesta.descrizione(),
                richiesta.inizio(),
                richiesta.fine(),
                richiesta.moltiplicatore()));
    auditService.registra(principal.getName(), "ADMIN_EVENTO_CREATO", evento.getNome());
    return ResponseEntity.status(HttpStatus.CREATED).body(EventoDTO.da(evento));
  }

  private Premio trovaPremio(Long id) {
    return premioRepository
        .findById(id)
        .orElseThrow(() -> ApiException.nonTrovato("Premio non trovato"));
  }

  private void applica(PremioRequestDTO richiesta, Premio premio) {
    premio.setNome(richiesta.nome());
    premio.setDescrizione(richiesta.descrizione());
    premio.setCostoPunti(richiesta.costoPunti());
    premio.setDisponibilita(richiesta.disponibilita());
    premio.setAttivo(richiesta.attivo() == null ? Boolean.TRUE : richiesta.attivo());
    premio.setCategoria(richiesta.categoria());
    premio.setUrlImmagine(richiesta.urlImmagine());
    premio.setPartner(richiesta.partner());
    premio.setValidoDa(richiesta.validoDa());
    premio.setValidoA(richiesta.validoA());
  }
}
