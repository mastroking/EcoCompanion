package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Saldo, storico e classifica.
 *
 * <p>Il costruttore di {@link StoricoPuntiService} puo' cambiare (nuovi
 * repository, es. quello dei {@code MovimentoPunti}): il servizio viene
 * creato con {@link TestFixtures#crea} scegliendo il costruttore piu'
 * lungo e passando i mock noti; gli eventuali repository nuovi ricevono
 * un mock con default sensati, e quello dei movimenti (se esiste) viene
 * stubbato con i movimenti di esempio. Anche i tipi di ritorno possono
 * passare da Map a DTO: le asserzioni leggono le proprieta' con
 * {@link TestFixtures#valore}.</p>
 */
class StoricoPuntiServiceTest {

    private final UtenteRepository utenteRepository = mock(UtenteRepository.class);
    private final PollutionRepository pollutionRepository = mock(PollutionRepository.class);
    private final RiscattoRepository riscattoRepository = mock(RiscattoRepository.class);

    private StoricoPuntiService service;

    @BeforeEach
    void setUp() {
        Utente ambra = TestFixtures.utente("ambra", 120);
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 2, 10, 0);
        LocalDateTime t3 = LocalDateTime.of(2026, 12, 3, 10, 0);

        when(utenteRepository.findByUsername("ambra")).thenReturn(Optional.of(ambra));
        when(pollutionRepository.findByUtenteUsername("ambra")).thenReturn(List.of(
                TestFixtures.rilevamento(100, 100, 100, t1),
                TestFixtures.rilevamento(90, 100, 100, t2))); // -10% CO2 = +10 punti
        Premio borraccia = TestFixtures.premio("Borraccia", 100, 5);
        when(riscattoRepository.findByUtenteUsernameOrderByTimestampDesc("ambra"))
                .thenReturn(List.of(TestFixtures.riscatto(ambra, borraccia, 100, t3)));

        // Se esiste MovimentoPuntiRepository, lo storico legge da li':
        // stubbalo con gli stessi movimenti (+10 guadagno, -100 riscatto).
        List<Object> movimenti = new ArrayList<>();
        Object guadagno = TestFixtures.movimentoPunti(
                ambra, "GUADAGNO", 10, "Riduzione inquinamento", t2);
        Object spesa = TestFixtures.movimentoPunti(
                ambra, "RISCATTO", -100, "Premio: Borraccia", t3);
        if (guadagno != null) {
            movimenti.add(spesa);
            movimenti.add(guadagno);
        }
        Object movimentiRepository =
                TestFixtures.repositoryMovimentiSePresente("ambra", movimenti);

        List<Object> forniti = new ArrayList<>(List.of(
                utenteRepository, pollutionRepository, riscattoRepository,
                TestFixtures.puntiService()));
        if (movimentiRepository != null) {
            forniti.add(movimentiRepository);
        }
        service = TestFixtures.crea(StoricoPuntiService.class, forniti.toArray());
    }

    @Test
    void saldoRestituiscePuntiEUsername() throws Exception {
        Object saldo = invoca("saldo", "ambra");
        assertNotNull(saldo);
        assertEquals(120, TestFixtures.valoreIntero(saldo, "punti", "saldo", "puntiEcologici"));
        assertEquals("ambra", TestFixtures.valore(saldo, "username"));
    }

    @Test
    void storicoUnisceGuadagniERiscatti() throws Exception {
        List<?> storico = comeLista(invoca("storico", "ambra"));
        assertEquals(2, storico.size(), "storico atteso con guadagno e riscatto: " + storico);
        assertEquals(10, puntiDelTipo(storico, "GUADAGNO"));
        assertEquals(-100, puntiDelTipo(storico, "RISCATTO"));
    }

    @Test
    void classificaOrdinaPerPosizione() throws Exception {
        when(utenteRepository.findTop10ByOrderByPuntiEcologiciDesc())
                .thenReturn(List.of(
                        TestFixtures.utente("ambra", 300),
                        TestFixtures.utente("kia", 150)));
        List<?> classifica = comeLista(invoca("classifica"));
        assertEquals(2, classifica.size());
        assertEquals(1, TestFixtures.valoreIntero(classifica.get(0), "posizione"));
        assertEquals("ambra", TestFixtures.valore(classifica.get(0), "username"));
        assertEquals(2, TestFixtures.valoreIntero(classifica.get(1), "posizione"));
    }

    // Invocazione via reflection: firma/ritorno possono evolvere (DTO,
    // paginazione) senza rompere la compilazione del test.
    private Object invoca(String metodo, Object... argomenti) throws Exception {
        for (java.lang.reflect.Method m : service.getClass().getMethods()) {
            if (m.getName().equals(metodo) && m.getParameterCount() == argomenti.length) {
                return m.invoke(service, argomenti);
            }
        }
        // Variante paginata: storico(username, Pageable)
        for (java.lang.reflect.Method m : service.getClass().getMethods()) {
            if (m.getName().equals(metodo)
                    && m.getParameterCount() == argomenti.length + 1) {
                Object[] conPagina = java.util.Arrays.copyOf(argomenti, argomenti.length + 1);
                conPagina[argomenti.length] =
                        org.springframework.data.domain.PageRequest.of(0, 20);
                return m.invoke(service, conPagina);
            }
        }
        throw new AssertionError("Metodo " + metodo + " non trovato su StoricoPuntiService");
    }

    private static List<?> comeLista(Object risultato) {
        if (risultato instanceof List<?> lista) {
            return lista;
        }
        if (risultato instanceof org.springframework.data.domain.Page<?> pagina) {
            return pagina.getContent();
        }
        throw new AssertionError("Risultato non e' una lista/pagina: " + risultato);
    }

    private static int puntiDelTipo(List<?> storico, String tipo) {
        return storico.stream()
                .filter(m -> tipo.equals(String.valueOf(
                        TestFixtures.valore(m, "tipo", "tipoMovimento", "categoria"))))
                .mapToInt(m -> TestFixtures.valoreIntero(m, "punti", "variazione", "delta"))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Movimento di tipo " + tipo + " assente in " + storico));
    }
}
