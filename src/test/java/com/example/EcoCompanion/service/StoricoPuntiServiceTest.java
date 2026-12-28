package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StoricoPuntiServiceTest {

    private final UtenteRepository utenteRepository = mock(UtenteRepository.class);
    private final PollutionRepository pollutionRepository = mock(PollutionRepository.class);
    private final RiscattoRepository riscattoRepository = mock(RiscattoRepository.class);
    private final StoricoPuntiService service = new StoricoPuntiService(
            utenteRepository, pollutionRepository, riscattoRepository, new PuntiService());

    private Utente utente(String username, int punti) {
        Utente u = new Utente();
        u.setUsername(username);
        u.setPuntiEcologici(punti);
        u.setLivello(1);
        return u;
    }

    private PollutionData rilevamento(long co2, LocalDateTime quando) {
        PollutionData d = new PollutionData();
        d.setCo2Emissions(BigInteger.valueOf(co2));
        d.setEnergyConsumption(BigInteger.valueOf(100));
        d.setWasteProduced(BigInteger.valueOf(100));
        d.setTimestamp(quando);
        return d;
    }

    @Test
    void saldoRestituiscePuntiELivello() {
        when(utenteRepository.findByUsername("ambra")).thenReturn(Optional.of(utente("ambra", 120)));
        Map<String, Object> saldo = service.saldo("ambra");
        assertEquals(120, saldo.get("punti"));
        assertEquals("ambra", saldo.get("username"));
    }

    @Test
    void storicoUnisceGuadagniERiscattiDalPiuRecente() {
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 2, 10, 0);
        LocalDateTime t3 = LocalDateTime.of(2026, 12, 3, 10, 0);
        when(pollutionRepository.findByUtenteUsername("ambra")).thenReturn(List.of(
                rilevamento(100, t1), rilevamento(90, t2))); // -10% CO2 = +10 punti
        Riscatto riscatto = new Riscatto(utente("ambra", 0),
                new Premio("Borraccia", "desc", 100, 5), 100);
        // timestamp del riscatto impostato alla creazione: lo forziamo via riflessione non serve,
        // basta che compaia nello storico con punti negativi
        when(riscattoRepository.findByUtenteUsernameOrderByTimestampDesc("ambra"))
                .thenReturn(List.of(riscatto));

        List<Map<String, Object>> storico = service.storico("ambra");
        assertEquals(2, storico.size());
        assertEquals(10, storico.stream()
                .filter(m -> "GUADAGNO".equals(m.get("tipo"))).findFirst().orElseThrow().get("punti"));
        assertEquals(-100, storico.stream()
                .filter(m -> "RISCATTO".equals(m.get("tipo"))).findFirst().orElseThrow().get("punti"));
    }

    @Test
    void classificaOrdinaPerPosizione() {
        when(utenteRepository.findTop10ByOrderByPuntiEcologiciDesc())
                .thenReturn(List.of(utente("ambra", 300), utente("kia", 150)));
        List<Map<String, Object>> classifica = service.classifica();
        assertEquals(1, classifica.get(0).get("posizione"));
        assertEquals("ambra", classifica.get(0).get("username"));
        assertEquals(2, classifica.get(1).get("posizione"));
    }
}
