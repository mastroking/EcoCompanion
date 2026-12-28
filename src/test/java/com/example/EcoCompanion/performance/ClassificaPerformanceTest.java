package com.example.EcoCompanion.performance;

import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prestazioni della classifica con seed massivo (voce 69): 1000 utenti in
 * H2, la query dei primi 10 (o la pagina equivalente) deve restare veloce
 * e restituire l'ordine giusto.
 *
 * <p>La soglia e' volutamente larga (2 s): il test deve intercettare
 * regressioni grossolane (es. caricare tutti gli utenti in memoria e
 * ordinarli in Java a ogni richiesta), non fare micro-benchmark.</p>
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
class ClassificaPerformanceTest {

    private static final int NUMERO_UTENTI = 1_000;
    private static final long SOGLIA_MILLIS = 2_000;

    @Autowired
    private UtenteRepository utenteRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void classificaConMilleUtentiRestaVeloce() throws Exception {
        List<Utente> utenti = new ArrayList<>(NUMERO_UTENTI);
        for (int i = 0; i < NUMERO_UTENTI; i++) {
            // Punti crescenti con l'indice: il primo in classifica e' l'ultimo seed.
            utenti.add(TestFixtures.utenteSeed(i, i));
        }
        utenteRepository.saveAll(utenti);
        entityManager.flush();
        entityManager.clear();

        long inizio = System.nanoTime();
        List<Utente> primi = primiDieci();
        long durataMillis = (System.nanoTime() - inizio) / 1_000_000;

        assertEquals(10, primi.size());
        assertEquals(NUMERO_UTENTI - 1, primi.get(0).getPuntiEcologici(),
                "in testa deve esserci l'utente con piu' punti");
        for (int i = 1; i < primi.size(); i++) {
            assertTrue(primi.get(i - 1).getPuntiEcologici()
                            >= primi.get(i).getPuntiEcologici(),
                    "classifica non ordinata in modo decrescente");
        }
        assertTrue(durataMillis < SOGLIA_MILLIS,
                "classifica troppo lenta: " + durataMillis + " ms per "
                        + NUMERO_UTENTI + " utenti (soglia " + SOGLIA_MILLIS + " ms)");
    }

    /**
     * Usa la query dedicata del repository se esiste ancora
     * (findTop10ByOrderByPuntiEcologiciDesc), altrimenti la pagina
     * ordinata equivalente: la paginazione (voce 52) puo' sostituirla.
     */
    @SuppressWarnings("unchecked")
    private List<Utente> primiDieci() throws Exception {
        for (Method metodo : utenteRepository.getClass().getMethods()) {
            if (metodo.getName().startsWith("findTop10")
                    && metodo.getParameterCount() == 0
                    && List.class.isAssignableFrom(metodo.getReturnType())) {
                return (List<Utente>) metodo.invoke(utenteRepository);
            }
        }
        return utenteRepository.findAll(PageRequest.of(0, 10,
                Sort.by(Sort.Direction.DESC, "puntiEcologici"))).getContent();
    }
}
