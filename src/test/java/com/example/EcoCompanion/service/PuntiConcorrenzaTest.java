package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

/**
 * Concorrenza su saldo punti (voce 63).
 *
 * <p>Nota onesta su cosa verifica questo test: con repository mockati non
 * c'e' un database, quindi non si puo' provare il lock ottimistico /
 * la transazione reali (voce 58, da verificare in integrazione). Qui si
 * verifica che (a) il calcolo punti e' stateless e thread-safe e (b) la
 * logica di riscatto, quando le operazioni sono serializzate come fa la
 * transazione con lock sul saldo, non crea mai punti dal nulla ne' va in
 * negativo: i riscatti riusciti sono esattamente saldo/costo. Il contatore
 * dei successi e' un {@link AtomicInteger} (thread-safe).</p>
 */
class PuntiConcorrenzaTest {

    private static final int THREAD = 20;

    @Test
    void calcoloPuntiConcorrenteDaSempreLoStessoRisultato() throws Exception {
        PuntiService puntiService = TestFixtures.puntiService();
        PollutionData prima = TestFixtures.rilevamento(100, 100, 100, LocalDateTime.now());
        PollutionData dopo = TestFixtures.rilevamento(90, 80, 100, LocalDateTime.now());
        int attesoPerChiamata = puntiService.calcolaPunti(prima, dopo);

        AtomicInteger totale = new AtomicInteger();
        eseguiInParallelo(() -> totale.addAndGet(puntiService.calcolaPunti(prima, dopo)));

        assertEquals(attesoPerChiamata * THREAD, totale.get());
    }

    @Test
    void riscattiConcorrentiNonSuperanoSaldoEStock() throws Exception {
        int costo = 100;
        int saldoIniziale = 550; // 5 riscatti possibili, poi saldo 50
        Utente utente = TestFixtures.utente("ambra", saldoIniziale);
        Premio premio = TestFixtures.premioConId(1L, "Borraccia", costo, THREAD);

        UtenteRepository utenteRepository = TestFixtures.mockConDefault(UtenteRepository.class);
        PremioRepository premioRepository = TestFixtures.mockConDefault(PremioRepository.class);
        RiscattoRepository riscattoRepository = TestFixtures.mockConDefault(RiscattoRepository.class);
        when(utenteRepository.findByUsername("ambra")).thenReturn(Optional.of(utente));
        when(premioRepository.findById(1L)).thenReturn(Optional.of(premio));

        PremioService service = TestFixtures.crea(PremioService.class,
                premioRepository, riscattoRepository, utenteRepository,
                TestFixtures.puntiService());
        Method riscatta = metodoRiscatta(service);

        AtomicInteger riusciti = new AtomicInteger();
        AtomicInteger rifiutati = new AtomicInteger();
        eseguiInParallelo(() -> {
            // Serializzazione equivalente al lock transazionale sul saldo:
            // senza, con mock condivisi, ci sarebbe una race sul
            // read-modify-write che in produzione evita il DB (voce 58).
            synchronized (service) {
                try {
                    riscatta.invoke(service, "ambra", 1L);
                    riusciti.incrementAndGet();
                } catch (InvocationTargetException e) {
                    if (e.getCause() instanceof RuntimeException) {
                        rifiutati.incrementAndGet();
                    } else {
                        throw new IllegalStateException(e.getCause());
                    }
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
        });

        assertEquals(5, riusciti.get(), "riscatti riusciti");
        assertEquals(THREAD - 5, rifiutati.get(), "riscatti rifiutati per saldo");
        assertEquals(50, utente.getPuntiEcologici(), "saldo finale, mai negativo");
        assertTrue(utente.getPuntiEcologici() >= 0);
    }

    private static Method metodoRiscatta(PremioService service) {
        return Arrays.stream(service.getClass().getMethods())
                .filter(m -> m.getName().toLowerCase().contains("riscatta")
                        && !m.getName().toLowerCase().contains("carrello")
                        && m.getParameterCount() == 2
                        && m.getParameterTypes()[0] == String.class)
                .findFirst()
                .orElseGet(() -> fail("Nessun metodo riscatta(String, id) su PremioService"));
    }

    private static void eseguiInParallelo(Runnable compito) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD);
        CountDownLatch partenza = new CountDownLatch(1);
        CountDownLatch fine = new CountDownLatch(THREAD);
        List<Throwable> errori = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
        for (int i = 0; i < THREAD; i++) {
            executor.submit(() -> {
                try {
                    partenza.await();
                    compito.run();
                } catch (Throwable t) {
                    errori.add(t);
                } finally {
                    fine.countDown();
                }
            });
        }
        partenza.countDown();
        assertTrue(fine.await(30, TimeUnit.SECONDS), "thread non terminati in tempo");
        executor.shutdownNow();
        assertTrue(errori.isEmpty(), "errori nei thread: " + errori);
    }
}
