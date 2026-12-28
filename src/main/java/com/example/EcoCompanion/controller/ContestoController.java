package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.ContestoDTO.ImprontaDTO;
import com.example.EcoCompanion.DTO.ContestoDTO.ImprontaRequestDTO;
import com.example.EcoCompanion.DTO.ContestoDTO.MeteoAriaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.AzioneVerdeDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.CondivisioneDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.EventoDTO;
import com.example.EcoCompanion.repository.EventoRepository;
import com.example.EcoCompanion.service.ContestoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Meteo/aria (29), calcolatore impronta (30), eventi (88), mappa (89), condivisione (85). */
@RestController
@RequestMapping({"/api", "/api/v1"})
@Validated
@Tag(name = "Contesto", description = "Meteo, calcolatore, eventi, mappa e condivisione")
public class ContestoController {

  private final ContestoService contestoService;
  private final EventoRepository eventoRepository;

  public ContestoController(ContestoService contestoService, EventoRepository eventoRepository) {
    this.contestoService = contestoService;
    this.eventoRepository = eventoRepository;
  }

  @Operation(
      summary = "Meteo e qualita' aria locali da Open-Meteo",
      description = "Se il servizio esterno e' irraggiungibile, disponibile=false")
  @GetMapping("/contesto/meteo-aria")
  public MeteoAriaDTO meteoAria(
      @RequestParam
          @DecimalMin(value = "-90", message = "Latitudine non valida")
          @DecimalMax(value = "90", message = "Latitudine non valida")
          double lat,
      @RequestParam
          @DecimalMin(value = "-180", message = "Longitudine non valida")
          @DecimalMax(value = "180", message = "Longitudine non valida")
          double lon) {
    return contestoService.meteoAria(lat, lon);
  }

  @Operation(
      summary = "Calcolatore impronta: stima kg CO2",
      description =
          "Esempio: {\"kmAuto\":100,\"kwh\":50,\"kgRifiuti\":10}. "
              + "I fattori usati sono nella risposta")
  @PostMapping("/calcolatore/impronta")
  public ImprontaDTO impronta(@Valid @RequestBody ImprontaRequestDTO richiesta) {
    return contestoService.calcolatoreImpronta(richiesta);
  }

  @Operation(summary = "Eventi attivi o in arrivo con moltiplicatore punti (pubblico)")
  @GetMapping("/eventi")
  public List<EventoDTO> eventi() {
    LocalDateTime adesso = LocalDateTime.now();
    return eventoRepository.findAllByOrderByInizioDesc().stream()
        .filter(evento -> evento.isAttivo() && !evento.getFine().isBefore(adesso))
        .map(EventoDTO::da)
        .toList();
  }

  @Operation(summary = "Azioni verdi sulla mappa (pubblico, dati seed)")
  @GetMapping("/mappa/azioni")
  public List<AzioneVerdeDTO> azioniVerdi() {
    return contestoService.azioniVerdi();
  }

  @Operation(summary = "Testo e link per condividere il tuo risultato sui social")
  @GetMapping("/condivisione/testo")
  public CondivisioneDTO condivisione(Principal principal) {
    return contestoService.condivisione(principal.getName());
  }
}
