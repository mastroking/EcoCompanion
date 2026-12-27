package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PuntiServiceTest {

    private final PuntiService service = new PuntiService();

    private PollutionData data(long co2, long energy, long waste) {
        PollutionData d = new PollutionData();
        d.setCo2Emissions(BigInteger.valueOf(co2));
        d.setEnergyConsumption(BigInteger.valueOf(energy));
        d.setWasteProduced(BigInteger.valueOf(waste));
        return d;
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
}
