package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import org.springframework.stereotype.Service;

import java.math.BigInteger;

/**
 * Regole dei punti ecologici: quando un nuovo rilevamento migliora
 * rispetto al precedente, l'utente guadagna punti in proporzione
 * alla riduzione di CO2, energia e rifiuti.
 */
@Service
public class PuntiService {

    public int calcolaPunti(PollutionData precedente, PollutionData nuovo) {
        if (precedente == null || nuovo == null) {
            return 0;
        }
        int punti = 0;
        punti += puntiPerRiduzione(precedente.getCo2Emissions(), nuovo.getCo2Emissions());
        punti += puntiPerRiduzione(precedente.getEnergyConsumption(), nuovo.getEnergyConsumption());
        punti += puntiPerRiduzione(precedente.getWasteProduced(), nuovo.getWasteProduced());
        return punti;
    }

    private int puntiPerRiduzione(BigInteger prima, BigInteger dopo) {
        if (prima == null || dopo == null || prima.signum() <= 0) {
            return 0;
        }
        BigInteger riduzione = prima.subtract(dopo);
        if (riduzione.signum() <= 0) {
            return 0;
        }
        // 1 punto ogni 1% di riduzione, fino a 100 punti per voce.
        int percentuale = riduzione.multiply(BigInteger.valueOf(100))
                .divide(prima).intValue();
        return Math.min(percentuale, 100);
    }
}
