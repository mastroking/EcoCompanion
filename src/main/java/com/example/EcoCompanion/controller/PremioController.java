package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.PremioDTO.CarrelloRequestDTO;
import com.example.EcoCompanion.DTO.PremioDTO.CausaDTO;
import com.example.EcoCompanion.DTO.PremioDTO.DonazioneRequestDTO;
import com.example.EcoCompanion.DTO.PremioDTO.PremioCatalogoDTO;
import com.example.EcoCompanion.DTO.PremioDTO.RiscattoDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PaginaDTO;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.service.PremioService;
import com.example.EcoCompanion.service.QrCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Catalogo premi, riscatti con codice/QR, carrello e donazioni (31-40). */
@RestController
@RequestMapping({"/api/premi", "/api/v1/premi"})
@Tag(name = "Premi", description = "Catalogo, riscatti, carrello e donazioni")
public class PremioController {

  private final PremioService premioService;
  private final QrCodeService qrCodeService;

  public PremioController(PremioService premioService, QrCodeService qrCodeService) {
    this.premioService = premioService;
    this.qrCodeService = qrCodeService;
  }

  @Operation(
      summary = "Catalogo premi paginato con filtri",
      description = "Pubblico. Filtri: categoria, partner, soloDisponibili")
  @GetMapping
  public PaginaDTO<PremioCatalogoDTO> catalogo(
      @RequestParam(required = false) String categoria,
      @RequestParam(required = false) String partner,
      @RequestParam(defaultValue = "false") boolean soloDisponibili,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return premioService.catalogo(
        categoria, partner, soloDisponibili, Math.max(0, page), clampSize(size));
  }

  @Operation(summary = "Elenco partner con premi in catalogo (voce 35)")
  @GetMapping("/partner")
  public List<java.util.Map<String, Object>> partner() {
    return premioService.catalogo(null, null, false, 0, 100).content().stream()
        .map(PremioCatalogoDTO::partner)
        .filter(java.util.Objects::nonNull)
        .distinct()
        .map(nome -> java.util.Map.<String, Object>of("nome", nome))
        .toList();
  }

  @Operation(summary = "Premi di un partner (pagina dedicata, voce 35)")
  @GetMapping("/partner/{partner}")
  public PaginaDTO<PremioCatalogoDTO> catalogoPartner(
      @PathVariable String partner,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return premioService.catalogo(null, partner, false, Math.max(0, page), clampSize(size));
  }

  @Operation(summary = "Riscatta un premio: codice univoco e QR per il ritiro")
  @PostMapping("/{id}/riscatta")
  public ResponseEntity<RiscattoDTO> riscatta(@PathVariable Long id, Principal principal) {
    Riscatto riscatto = premioService.riscatta(principal.getName(), id);
    return ResponseEntity.status(HttpStatus.CREATED).body(RiscattoDTO.da(riscatto));
  }

  @Operation(
      summary = "Carrello premi: riscatto multiplo in un'unica operazione",
      description = "Esempio: {\"premioIds\":[1,3]}. Se uno fallisce, nessuno viene riscattato")
  @PostMapping("/carrello")
  public ResponseEntity<List<RiscattoDTO>> carrello(
      @Valid @RequestBody CarrelloRequestDTO richiesta, Principal principal) {
    List<RiscattoDTO> riscatti =
        premioService.riscattaCarrello(principal.getName(), richiesta.premioIds()).stream()
            .map(RiscattoDTO::da)
            .toList();
    return ResponseEntity.status(HttpStatus.CREATED).body(riscatti);
  }

  @Operation(summary = "I tuoi riscatti con stato, codice e scadenza ritiro")
  @GetMapping("/miei-riscatti")
  public List<RiscattoDTO> mieiRiscatti(Principal principal) {
    return premioService.mieiRiscatti(principal.getName()).stream().map(RiscattoDTO::da).toList();
  }

  @Operation(summary = "QR code SVG del codice riscatto")
  @GetMapping(value = "/riscatti/{id}/qr.svg", produces = "image/svg+xml")
  public ResponseEntity<String> qrRiscatto(@PathVariable Long id, Principal principal) {
    Riscatto riscatto = premioService.riscattoDi(principal.getName(), id);
    String codice = riscatto.getCodice() == null ? "ECO-" + riscatto.getId() : riscatto.getCodice();
    return ResponseEntity.ok()
        .contentType(MediaType.valueOf("image/svg+xml"))
        .body(qrCodeService.qrSvg(codice, 240));
  }

  @Operation(summary = "Cause ambientali a cui donare i punti")
  @GetMapping("/cause")
  public List<CausaDTO> cause() {
    return premioService.cause();
  }

  @Operation(summary = "Dona punti a una causa ambientale")
  @PostMapping("/dona")
  public CausaDTO dona(@Valid @RequestBody DonazioneRequestDTO richiesta, Principal principal) {
    return premioService.dona(principal.getName(), richiesta.causaId(), richiesta.punti());
  }

  private int clampSize(int size) {
    return Math.max(1, Math.min(size, 100));
  }
}
