package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.PollutionDTO.EsitoRilevamentoDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.ImportCsvDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.PollutionDataDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.PollutionRequestDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.PollutionStatsDTO;
import com.example.EcoCompanion.service.PollutionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.io.IOException;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Rilevamenti di inquinamento: inserimento, elenco, statistiche e import CSV (28). */
@RestController
@RequestMapping({"/api/pollution", "/api/v1/pollution"})
@Tag(name = "Inquinamento", description = "Rilevamenti CO2, energia e rifiuti")
public class PollutionController {

  private final PollutionService pollutionService;

  public PollutionController(PollutionService pollutionService) {
    this.pollutionService = pollutionService;
  }

  @Operation(
      summary = "Registra un rilevamento",
      description =
          "Esempio: {\"co2Emissions\":90,\"energyConsumption\":80,\"wasteProduced\":40}. "
              + "Se migliora rispetto al precedente, guadagni punti.")
  @PostMapping({"", "/data"})
  public ResponseEntity<EsitoRilevamentoDTO> addPollutionData(
      @Valid @RequestBody PollutionRequestDTO richiesta, Principal principal) {
    EsitoRilevamentoDTO esito =
        pollutionService.registraRilevamento(
            principal.getName(),
            richiesta.co2Emissions(),
            richiesta.energyConsumption(),
            richiesta.wasteProduced());
    return ResponseEntity.status(HttpStatus.CREATED).body(esito);
  }

  @Operation(summary = "Elenco dei tuoi rilevamenti, dal piu' vecchio")
  @GetMapping({"", "/data"})
  public List<PollutionDataDTO> getPollutionData(Principal principal) {
    return pollutionService.getPollutionData(principal.getName()).stream()
        .map(PollutionDataDTO::da)
        .toList();
  }

  @Operation(summary = "Statistiche aggregate: totali e medie per voce")
  @GetMapping("/stats")
  public PollutionStatsDTO getStats(Principal principal) {
    return pollutionService.statistiche(principal.getName());
  }

  @Operation(
      summary = "Importa rilevamenti da CSV",
      description = "Formato: co2,energia,rifiuti per riga, intestazione facoltativa")
  @PostMapping(value = "/import-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ImportCsvDTO importCsv(
      @RequestParam("file") MultipartFile file, Principal principal) throws IOException {
    return pollutionService.importaCsv(principal.getName(), file.getInputStream());
  }
}
