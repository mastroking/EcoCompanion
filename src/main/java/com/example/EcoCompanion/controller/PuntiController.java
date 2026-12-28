package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.service.StoricoPuntiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/punti")
public class PuntiController {

    private final StoricoPuntiService storicoPuntiService;

    public PuntiController(StoricoPuntiService storicoPuntiService) {
        this.storicoPuntiService = storicoPuntiService;
    }

    @GetMapping("/saldo")
    public Map<String, Object> saldo(Principal principal) {
        return storicoPuntiService.saldo(principal.getName());
    }

    @GetMapping("/storico")
    public List<Map<String, Object>> storico(Principal principal) {
        return storicoPuntiService.storico(principal.getName());
    }

    @GetMapping("/classifica")
    public List<Map<String, Object>> classifica() {
        return storicoPuntiService.classifica();
    }
}
