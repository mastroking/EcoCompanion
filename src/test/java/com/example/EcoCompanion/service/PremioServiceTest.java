package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Riscatto premi (voce 62): saldo insufficiente, stock esaurito, doppio
 * riscatto e carrello.
 *
 * <p>Il servizio e' creato con {@link TestFixtures#crea} (costruttore piu'
 * lungo, mock per i repository noti e per eventuali repository nuovi) e i
 * metodi sono invocati via reflection, cosi' il test regge cambi di firma
 * e il passaggio a DTO di risposta.</p>
 */
class PremioServiceTest {

    private UtenteRepository utenteRepository;
    private PremioRepository premioRepository;
    private RiscattoRepository riscattoRepository;
    private PremioService service;

    private Utente utente;
    private Premio premio;

    @BeforeEach
    void setUp() {
        utenteRepository = TestFixtures.mockConDefault(UtenteRepository.class);
        premioRepository = TestFixtures.mockConDefault(PremioRepository.class);
        riscattoRepository = TestFixtures.mockConDefault(RiscattoRepository.class);
        service = TestFixtures.crea(PremioService.class,
                premioRepository, riscattoRepository, utenteRepository,
                TestFixtures.puntiService());

        utente = TestFixtures.utente("ambra", 150);
        premio = TestFixtures.premioConId(1L, "Borraccia", 100, 5);
        when(utenteRepository.findByUsername("ambra")).thenReturn(Optional.of(utente));
        when(premioRepository.findById(1L)).thenReturn(Optional.of(premio));
    }

    @Test
    void riscattoOkScalaPuntiEStock() throws Exception {
        riscatta("ambra", 1L);
        assertEquals(50, utente.getPuntiEcologici());
        assertEquals(4, stockDi(premio));
    }

    @Test
    void saldoInsufficienteVieneRifiutato() {
        utente.setPuntiEcologici(50); // premio da 100
        assertThrows(RuntimeException.class, () -> riscatta("ambra", 1L));
        assertEquals(50, utente.getPuntiEcologici(), "il saldo non deve cambiare");
        assertEquals(5, stockDi(premio), "lo stock non deve cambiare");
    }

    @Test
    void stockEsauritoVieneRifiutato() {
        TestFixtures.imposta(premio, 0, "disponibilita", "stock", "quantita");
        assertThrows(RuntimeException.class, () -> riscatta("ambra", 1L));
        assertEquals(150, utente.getPuntiEcologici(), "il saldo non deve cambiare");
    }

    @Test
    void doppioRiscattoOltreSaldoVieneRifiutato() throws Exception {
        // 150 punti, premio da 100: il primo passa, il secondo no.
        riscatta("ambra", 1L);
        assertThrows(RuntimeException.class, () -> riscatta("ambra", 1L));
        assertEquals(50, utente.getPuntiEcologici());
    }

    @Test
    void doppioRiscattoOltreStockVieneRifiutato() throws Exception {
        utente.setPuntiEcologici(1_000);
        TestFixtures.imposta(premio, 1, "disponibilita", "stock", "quantita");
        riscatta("ambra", 1L);
        assertThrows(RuntimeException.class, () -> riscatta("ambra", 1L));
        assertEquals(900, utente.getPuntiEcologici());
        assertEquals(0, stockDi(premio));
    }

    @Test
    void carrelloRiscattaPiuPremiInUnaOperazione() throws Exception {
        Premio secondo = TestFixtures.premioConId(2L, "Pianta", 40, 3);
        TestFixtures.imposta(premio, 60, "costoPunti", "costo");
        when(premioRepository.findById(2L)).thenReturn(Optional.of(secondo));
        when(premioRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(premio, secondo));

        invocaCarrello("ambra", List.of(1L, 2L));

        // 150 - 60 - 40 = 50, stock scalato su entrambi.
        assertEquals(50, utente.getPuntiEcologici());
        assertEquals(4, stockDi(premio));
        assertEquals(2, stockDi(secondo));
    }

    @Test
    void carrelloOltreSaldoNonScalaNulla() throws Exception {
        Premio secondo = TestFixtures.premioConId(2L, "Pianta", 100, 3);
        when(premioRepository.findById(2L)).thenReturn(Optional.of(secondo));
        when(premioRepository.findAllById(org.mockito.ArgumentMatchers.anyIterable()))
                .thenReturn(List.of(premio, secondo));

        // Totale 200 > saldo 150: operazione rifiutata per intero.
        assertThrows(RuntimeException.class, () -> invocaCarrello("ambra", List.of(1L, 2L)));
        assertEquals(150, utente.getPuntiEcologici());
        assertEquals(5, stockDi(premio));
        assertEquals(3, stockDi(secondo));
    }

    // ------------------------------------------------------------------

    private static int stockDi(Premio premio) {
        return TestFixtures.valoreIntero(premio,
                "disponibilita", "stock", "quantita", "quantitaDisponibile");
    }

    private Object riscatta(String username, long premioId) throws Exception {
        Method metodo = Arrays.stream(service.getClass().getMethods())
                .filter(m -> m.getName().toLowerCase().contains("riscatta")
                        && !m.getName().toLowerCase().contains("carrello")
                        && m.getParameterCount() == 2
                        && m.getParameterTypes()[0] == String.class)
                .findFirst()
                .orElseGet(() -> fail("Nessun metodo riscatta(String, id) su PremioService"));
        return invoca(metodo, username, premioId);
    }

    private Object invocaCarrello(String username, List<Long> premioIds) throws Exception {
        Method metodo = Arrays.stream(service.getClass().getMethods())
                .filter(m -> {
                    String nome = m.getName().toLowerCase();
                    return (nome.contains("carrello") || nome.contains("checkout")
                            || nome.contains("multipl") || nome.contains("acquista"))
                            && m.getParameterCount() == 2
                            && m.getParameterTypes()[0] == String.class
                            && Collection.class.isAssignableFrom(m.getParameterTypes()[1]);
                })
                .findFirst()
                .orElseGet(() -> fail("Nessun metodo carrello (String, Collection) su "
                        + "PremioService: il contratto prevede il riscatto multiplo"));
        return invoca(metodo, username, elementiCarrello(metodo, premioIds));
    }

    /** Elementi del carrello: id semplici oppure DTO con premioId/quantita'. */
    private static List<?> elementiCarrello(Method metodo, List<Long> premioIds) throws Exception {
        if (metodo.getGenericParameterTypes()[1] instanceof ParameterizedType tipo
                && tipo.getActualTypeArguments().length == 1
                && tipo.getActualTypeArguments()[0] instanceof Class<?> elemento
                && elemento != Long.class && elemento != Object.class) {
            List<Object> elementi = new java.util.ArrayList<>();
            for (Long id : premioIds) {
                Object dto = elemento.getDeclaredConstructor().newInstance();
                TestFixtures.imposta(dto, id, "premioId", "id", "idPremio");
                TestFixtures.imposta(dto, 1, "quantita", "quantitaRichiesta", "pezzi");
                elementi.add(dto);
            }
            return elementi;
        }
        return premioIds;
    }

    private Object invoca(Method metodo, Object... argomenti) throws Exception {
        try {
            return metodo.invoke(service, argomenti);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw e;
        }
    }
}
