package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.service.PremioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/premi")
public class PremioController {

    private final PremioService premioService;

    public PremioController(PremioService premioService) {
        this.premioService = premioService;
    }

    @GetMapping
    public List<Premio> catalogo() {
        return premioService.catalogo();
    }

    @PostMapping("/{id}/riscatta")
    public ResponseEntity<Map<String, Object>> riscatta(@PathVariable Long id, Principal principal) {
        Riscatto riscatto = premioService.riscatta(principal.getName(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "riscattoId", riscatto.getId(),
                "premio", riscatto.getPremio().getNome(),
                "puntiSpesi", riscatto.getPuntiSpesi(),
                "stato", riscatto.getStato()));
    }

    @GetMapping("/miei-riscatti")
    public List<Map<String, Object>> mieiRiscatti(Principal principal) {
        return premioService.mieiRiscatti(principal.getName()).stream()
                .map(r -> Map.<String, Object>of(
                        "riscattoId", r.getId(),
                        "premio", r.getPremio().getNome(),
                        "puntiSpesi", r.getPuntiSpesi(),
                        "stato", r.getStato(),
                        "timestamp", r.getTimestamp().toString()))
                .toList();
    }
}
