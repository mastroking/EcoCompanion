package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.PuntiDTO.ClassificaEntryDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.ConfrontoMediaDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.MovimentoDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.ObiettiviDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PaginaDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PuntoAndamentoDTO;
import com.example.EcoCompanion.service.StoricoPuntiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Saldo, storico, classifica, obiettivi, andamento e confronto media (24-27, 52). */
@RestController
@RequestMapping({"/api/punti", "/api/v1/punti"})
@Tag(name = "Punti", description = "Saldo, storico movimenti, classifica e obiettivi")
public class PuntiController {

  private final StoricoPuntiService storicoPuntiService;

  public PuntiController(StoricoPuntiService storicoPuntiService) {
    this.storicoPuntiService = storicoPuntiService;
  }

  @Operation(summary = "Saldo punti, livello e streak")
  @GetMapping("/saldo")
  public Map<String, Object> saldo(Principal principal) {
    return storicoPuntiService.saldo(principal.getName());
  }

  @Operation(summary = "Storico movimenti paginato, dal piu' recente")
  @GetMapping("/storico")
  public PaginaDTO<MovimentoDTO> storico(
      Principal principal,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return storicoPuntiService.storicoPaginato(
        principal.getName(), Math.max(0, page), clampSize(size));
  }

  @Operation(
      summary = "Classifica utenti paginata (default top 10)",
      description = "Pubblica: non richiede autenticazione")
  @GetMapping("/classifica")
  public PaginaDTO<ClassificaEntryDTO> classifica(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    return storicoPuntiService.classificaPaginata(Math.max(0, page), clampSize(size));
  }

  @Operation(summary = "Obiettivi settimanale e mensile con progresso")
  @GetMapping("/obiettivi")
  public ObiettiviDTO obiettivi(Principal principal) {
    return storicoPuntiService.obiettivi(principal.getName());
  }

  @Operation(summary = "Andamento nel tempo di CO2, energia e rifiuti")
  @GetMapping("/andamento")
  public List<PuntoAndamentoDTO> andamento(Principal principal) {
    return storicoPuntiService.andamento(principal.getName());
  }

  @Operation(summary = "Confronto anonimizzato con la media degli altri utenti")
  @GetMapping("/confronto-media")
  public ConfrontoMediaDTO confrontoMedia(Principal principal) {
    return storicoPuntiService.confrontoMedia(principal.getName());
  }

  private int clampSize(int size) {
    return Math.max(1, Math.min(size, 100));
  }
}
