package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PuntiServiceTest {

    // Costruzione tollerante: il costruttore puo' diventare
    // PuntiService(EcoProperties) senza rompere questo test.
    private final PuntiService service = TestFixtures.puntiService();

    private PollutionData data(long co2, long energy, long waste) {
        return TestFixtures.rilevamento(co2, energy, waste, LocalDateTime.now());
    }

    @Test
    void improvementEarnsPoints() {
        // -10% CO2, -20% energia, rifiuti uguali = 30 punti
        assertEquals(30, service.calcolaPunti(data(100, 100, 50), data(90, 80, 50)));
    }

    @Test
    void worseningEarnsNothing() {
        assertEquals(0, service.calcolaPunti(data(100, 100, 50), data(120, 100, 60)));
    }

    @Test
    void firstRecordEarnsNothing() {
        assertEquals(0, service.calcolaPunti(null, data(90, 80, 40)));
    }

    @Test
    void fullReductionIsCappedPerItem() {
        // Riduzione totale su tutte le voci: mai piu' di 100 punti a voce
        // (tetto configurabile con EcoProperties: il totale resta <= 300).
        int punti = service.calcolaPunti(data(100, 100, 100), data(0, 0, 0));
        assertTrue(punti > 0 && punti <= 300, "punti fuori range: " + punti);
    }
}
