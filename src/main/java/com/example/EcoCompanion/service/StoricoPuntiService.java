package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Saldo, storico movimenti e classifica dei punti ecologici.
 * Lo storico e' ricostruito dai dati esistenti: punti guadagnati a ogni
 * rilevamento migliorato (ricalcolati con PuntiService) e punti spesi
 * nei riscatti, senza bisogno di una tabella movimenti separata.
 */
@Service
public class StoricoPuntiService {

    private final UtenteRepository utenteRepository;
    private final PollutionRepository pollutionRepository;
    private final RiscattoRepository riscattoRepository;
    private final PuntiService puntiService;

    public StoricoPuntiService(UtenteRepository utenteRepository,
                               PollutionRepository pollutionRepository,
                               RiscattoRepository riscattoRepository,
                               PuntiService puntiService) {
        this.utenteRepository = utenteRepository;
        this.pollutionRepository = pollutionRepository;
        this.riscattoRepository = riscattoRepository;
        this.puntiService = puntiService;
    }

    public Map<String, Object> saldo(String username) {
        Utente utente = utenteRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));
        return Map.of(
                "username", utente.getUsername(),
                "punti", utente.getPuntiEcologici() == null ? 0 : utente.getPuntiEcologici(),
                "livello", utente.getLivello() == null ? 1 : utente.getLivello());
    }

    public List<Map<String, Object>> storico(String username) {
        List<Map<String, Object>> movimenti = new ArrayList<>();

        List<PollutionData> rilevamenti = new ArrayList<>(
                pollutionRepository.findByUtenteUsername(username));
        rilevamenti.sort(Comparator.comparing(PollutionData::getTimestamp,
                Comparator.nullsFirst(Comparator.naturalOrder())));
        PollutionData precedente = null;
        for (PollutionData rilevamento : rilevamenti) {
            int guadagnati = puntiService.calcolaPunti(precedente, rilevamento);
            if (guadagnati > 0) {
                movimenti.add(movimento("GUADAGNO", guadagnati,
                        "Riduzione inquinamento", rilevamento.getTimestamp()));
            }
            precedente = rilevamento;
        }

        riscattoRepository.findByUtenteUsernameOrderByTimestampDesc(username)
                .forEach(r -> movimenti.add(movimento("RISCATTO", -r.getPuntiSpesi(),
                        "Premio: " + r.getPremio().getNome(), r.getTimestamp())));

        movimenti.sort(Comparator.<Map<String, Object>, LocalDateTime>comparing(
                m -> (LocalDateTime) m.get("timestamp"),
                Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
        return movimenti;
    }

    public List<Map<String, Object>> classifica() {
        List<Utente> migliori = utenteRepository.findTop10ByOrderByPuntiEcologiciDesc();
        List<Map<String, Object>> classifica = new ArrayList<>();
        for (int i = 0; i < migliori.size(); i++) {
            Utente utente = migliori.get(i);
            classifica.add(Map.of(
                    "posizione", i + 1,
                    "username", utente.getUsername(),
                    "punti", utente.getPuntiEcologici() == null ? 0 : utente.getPuntiEcologici(),
                    "livello", utente.getLivello() == null ? 1 : utente.getLivello()));
        }
        return classifica;
    }

    private Map<String, Object> movimento(String tipo, int punti, String descrizione,
                                          LocalDateTime timestamp) {
        return Map.of(
                "tipo", tipo,
                "punti", punti,
                "descrizione", descrizione,
                "timestamp", timestamp == null ? LocalDateTime.now() : timestamp);
    }
}
