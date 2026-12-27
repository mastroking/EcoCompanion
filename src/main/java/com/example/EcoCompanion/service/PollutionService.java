package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.entity.PollutionStats;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class PollutionService {

    private final PollutionRepository pollutionRepository;
    private final UtenteRepository utenteRepository;
    private final PuntiService puntiService;

    public PollutionService(PollutionRepository pollutionRepository,
                            UtenteRepository utenteRepository,
                            PuntiService puntiService) {
        this.pollutionRepository = pollutionRepository;
        this.utenteRepository = utenteRepository;
        this.puntiService = puntiService;
    }

    @Transactional
    public PollutionData addPollutionData(PollutionData pollutionData, String username) {
        Utente utente = utenteRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));

        PollutionData precedente = pollutionRepository.findByUtenteUsername(username).stream()
                .max(Comparator.comparing(PollutionData::getTimestamp,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElse(null);

        pollutionData.setUtente(utente);
        pollutionData.setTimestamp(LocalDateTime.now());
        PollutionData salvato = pollutionRepository.save(pollutionData);

        int puntiGuadagnati = puntiService.calcolaPunti(precedente, salvato);
        if (puntiGuadagnati > 0) {
            int attuali = utente.getPuntiEcologici() == null ? 0 : utente.getPuntiEcologici();
            utente.setPuntiEcologici(attuali + puntiGuadagnati);
            utenteRepository.save(utente);
        }
        return salvato;
    }

    public List<PollutionData> getPollutionData(String username) {
        return pollutionRepository.findByUtenteUsername(username);
    }

    public PollutionStats calculateStats(String username) {
        PollutionStats stats = new PollutionStats();
        List<PollutionData> data = pollutionRepository.findByUtenteUsername(username);
        if (data.isEmpty()) {
            stats.setAverageCo2(BigInteger.ZERO);
            stats.setAverageEnergy(BigInteger.ZERO);
            stats.setAverageWaste(BigInteger.ZERO);
            return stats;
        }
        BigInteger totalCo2 = BigInteger.ZERO, totalEnergy = BigInteger.ZERO, totalWaste = BigInteger.ZERO;
        for (PollutionData entry : data) {
            if (entry.getCo2Emissions() != null) totalCo2 = totalCo2.add(entry.getCo2Emissions());
            if (entry.getEnergyConsumption() != null) totalEnergy = totalEnergy.add(entry.getEnergyConsumption());
            if (entry.getWasteProduced() != null) totalWaste = totalWaste.add(entry.getWasteProduced());
        }
        BigInteger count = BigInteger.valueOf(data.size());
        stats.setAverageCo2(totalCo2.divide(count));
        stats.setAverageEnergy(totalEnergy.divide(count));
        stats.setAverageWaste(totalWaste.divide(count));
        return stats;
    }
}
