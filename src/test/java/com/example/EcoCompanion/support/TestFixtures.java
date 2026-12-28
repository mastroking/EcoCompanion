package com.example.EcoCompanion.support;

import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.service.PuntiService;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Factory di dati di test riutilizzabili (voce 68).
 *
 * <p>I costruttori dei servizi possono cambiare mentre il backend evolve
 * (es. {@code PuntiService} potrebbe richiedere {@code EcoProperties},
 * {@code StoricoPuntiService} nuovi repository): {@link #crea} sceglie via
 * reflection il costruttore piu' lungo e fornisce, per ogni parametro, in
 * ordine: un oggetto passato esplicitamente (i mock che il test deve
 * stubbare), un mock per interfacce/classi astratte (repository), una
 * istanza creata con costruttore vuoto (es. {@code EcoProperties} con i
 * suoi default), oppure un valore di default per primitivi/String.
 * Cosi' i test non si rompono a ogni cambio di firma.</p>
 *
 * <p>Anche i setter delle entita' sono impostati in modo tollerante
 * ({@link #imposta}): se un campo viene rinominato (es. disponibilita'
 * -&gt; stock) o cambia tipo (es. livello intero -&gt; enum), la fixture
 * prova i nomi/tipi alternativi invece di non compilare.</p>
 */
public final class TestFixtures {

    private TestFixtures() {
    }

    // ------------------------------------------------------------------
    // Costruzione tollerante dei servizi
    // ------------------------------------------------------------------

    /**
     * Crea un'istanza di {@code tipo} usando il costruttore piu' lungo.
     * Gli oggetti in {@code forniti} vengono usati per i parametri di tipo
     * compatibile (passare qui i mock da stubbare).
     */
    public static <T> T crea(Class<T> tipo, Object... forniti) {
        List<Constructor<?>> costruttori = new ArrayList<>(Arrays.asList(tipo.getDeclaredConstructors()));
        costruttori.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()).reversed());
        RuntimeException ultimoErrore = null;
        for (Constructor<?> costruttore : costruttori) {
            try {
                Object[] argomenti = new Object[costruttore.getParameterCount()];
                Class<?>[] tipi = costruttore.getParameterTypes();
                for (int i = 0; i < tipi.length; i++) {
                    argomenti[i] = argomentoPer(tipi[i], forniti);
                }
                costruttore.setAccessible(true);
                return tipo.cast(costruttore.newInstance(argomenti));
            } catch (Exception e) {
                ultimoErrore = new IllegalStateException(
                        "Costruttore non utilizzabile: " + costruttore, e);
            }
        }
        throw new IllegalStateException("Impossibile creare " + tipo.getName(), ultimoErrore);
    }

    private static Object argomentoPer(Class<?> tipoParametro, Object[] forniti) throws Exception {
        for (Object fornito : forniti) {
            if (fornito != null && tipoParametro.isInstance(fornito)) {
                return fornito;
            }
        }
        if (tipoParametro.isInterface() || Modifier.isAbstract(tipoParametro.getModifiers())) {
            return mockConDefault(tipoParametro);
        }
        if (tipoParametro == String.class) {
            return "";
        }
        if (tipoParametro.isPrimitive()) {
            return tipoParametro == boolean.class ? false : 0;
        }
        // Classe concreta (es. EcoProperties, PuntiService): prova il
        // costruttore vuoto, altrimenti ricorri su crea().
        try {
            Constructor<?> vuoto = tipoParametro.getDeclaredConstructor();
            vuoto.setAccessible(true);
            return vuoto.newInstance();
        } catch (NoSuchMethodException e) {
            return crea(tipoParametro);
        }
    }

    /**
     * Mock con risposte di default sensate per i repository Spring Data:
     * liste vuote, Optional vuoto, pagina vuota, zero/false. Evita NPE
     * quando un servizio usa un repository nuovo che il test non stubba.
     */
    public static <T> T mockConDefault(Class<T> tipo) {
        Answer<Object> risposta = invocazione -> {
            Class<?> ritorno = invocazione.getMethod().getReturnType();
            if (List.class.isAssignableFrom(ritorno)) {
                return new ArrayList<>();
            }
            if (Optional.class.isAssignableFrom(ritorno)) {
                return Optional.empty();
            }
            if (Page.class.isAssignableFrom(ritorno)) {
                return new PageImpl<>(List.of());
            }
            if (ritorno == boolean.class || ritorno == Boolean.class) {
                return false;
            }
            if (ritorno.isPrimitive()) {
                return 0;
            }
            if (ritorno.isInstance(invocazione.getMock())) {
                return invocazione.getMock();
            }
            // save(...) e simili: restituisci l'argomento se compatibile.
            if (invocazione.getArguments().length == 1
                    && ritorno.isInstance(invocazione.getArgument(0))) {
                return invocazione.getArgument(0);
            }
            return null;
        };
        return Mockito.mock(tipo, risposta);
    }

    /** PuntiService comunque sia il suo costruttore (vuoto o con EcoProperties). */
    public static PuntiService puntiService() {
        return crea(PuntiService.class);
    }

    /**
     * Se esiste un repository dei movimenti punti (contratto backend:
     * MovimentoPunti), ne crea un mock gia' stubbato in modo che i metodi
     * di lettura per utente restituiscano i movimenti passati. Restituisce
     * {@code null} se la classe non esiste (ancora): in quel caso lo storico
     * viene ricostruito dai rilevamenti/riscatti come prima.
     */
    public static Object repositoryMovimentiSePresente(String username, List<?> movimenti) {
        for (String nomeClasse : List.of(
                "com.example.EcoCompanion.repository.MovimentoPuntiRepository",
                "com.example.EcoCompanion.repository.MovimentiPuntiRepository")) {
            try {
                Class<?> tipoRepo = Class.forName(nomeClasse);
                Object mock = mockConDefault(tipoRepo);
                for (Method metodo : tipoRepo.getMethods()) {
                    String nome = metodo.getName().toLowerCase();
                    boolean letturaPerUtente = (nome.startsWith("find") || nome.startsWith("get"))
                            && (nome.contains("username") || nome.contains("utente"));
                    if (!letturaPerUtente) {
                        continue;
                    }
                    Object valore = Page.class.isAssignableFrom(metodo.getReturnType())
                            ? new PageImpl<>(movimenti)
                            : movimenti;
                    // Stub generico: qualunque argomento (username, Pageable...).
                    Mockito.when(metodo.invoke(mock, argomentiMatcher(metodo)))
                            .thenReturn(valore);
                }
                return mock;
            } catch (ClassNotFoundException e) {
                // repository non ancora introdotto: si continua
            } catch (Exception e) {
                throw new IllegalStateException("Stub movimenti fallito per " + nomeClasse, e);
            }
        }
        return null;
    }

    private static Object[] argomentiMatcher(Method metodo) {
        Object[] argomenti = new Object[metodo.getParameterCount()];
        Arrays.fill(argomenti, Mockito.any());
        return argomenti;
    }

    /**
     * Crea un MovimentoPunti via reflection (la classe puo' non esistere
     * ancora a tempo di scrittura dei test): imposta tipo/punti/descrizione/
     * timestamp/utente con i nomi noti, ignorando quelli assenti.
     */
    public static Object movimentoPunti(Utente utente, String tipo, int punti,
                                        String descrizione, LocalDateTime quando) {
        try {
            Class<?> classe = Class.forName("com.example.EcoCompanion.entity.MovimentoPunti");
            Object movimento = classe.getDeclaredConstructor().newInstance();
            imposta(movimento, punti, "punti", "variazione", "delta", "quantita");
            imposta(movimento, descrizione, "descrizione", "motivo", "causale");
            imposta(movimento, quando, "timestamp", "data", "creatoIl", "dataMovimento");
            imposta(movimento, utente, "utente", "user");
            // tipo puo' essere String o enum: imposta() gestisce entrambi.
            imposta(movimento, tipo, "tipo", "tipoMovimento", "categoria");
            return movimento;
        } catch (ClassNotFoundException e) {
            return null;
        } catch (Exception e) {
            throw new IllegalStateException("Impossibile creare MovimentoPunti di test", e);
        }
    }

    // ------------------------------------------------------------------
    // Entita' di esempio
    // ------------------------------------------------------------------

    public static Utente utente(String username, int punti) {
        Utente utente = new Utente();
        utente.setUsername(username);
        utente.setNome("Nome" + username);
        utente.setCognome("Cognome" + username);
        utente.setEmail(username + "@example.test");
        utente.setCodiceFiscale(codiceFiscaleFinto(username.hashCode()));
        utente.setDataNascita(LocalDate.of(1990, 1, 1));
        utente.setGenere("F");
        utente.setPasswordHash("hash-finto-di-test");
        utente.setPuntiEcologici(punti);
        imposta(utente, 1, "livello");
        imposta(utente, "USER", "ruolo", "role");
        return utente;
    }

    /** Utente completo e univoco per seed massivi (indici diversi = vincoli unique ok). */
    public static Utente utenteSeed(int indice, int punti) {
        Utente utente = utente("utente" + indice, punti);
        utente.setEmail("utente" + indice + "@example.test");
        utente.setCodiceFiscale(codiceFiscaleFinto(indice));
        return utente;
    }

    /** Codice fiscale finto di 16 caratteri alfanumerici, univoco per seme. */
    public static String codiceFiscaleFinto(int seme) {
        String base = "TST" + String.format("%013d", Math.abs((long) seme) % 10_000_000_000_000L);
        return base.substring(0, 16).toUpperCase();
    }

    public static Premio premio(String nome, int costoPunti, int stock) {
        Premio premio = new Premio();
        imposta(premio, nome, "nome", "titolo");
        imposta(premio, "Descrizione di test per " + nome, "descrizione");
        imposta(premio, costoPunti, "costoPunti", "costo", "puntiRichiesti", "prezzoPunti");
        imposta(premio, stock, "disponibilita", "stock", "quantita", "quantitaDisponibile");
        imposta(premio, true, "attivo", "active");
        imposta(premio, "GENERALE", "categoria");
        return premio;
    }

    public static Premio premioConId(long id, String nome, int costoPunti, int stock) {
        Premio premio = premio(nome, costoPunti, stock);
        imposta(premio, id, "id");
        return premio;
    }

    public static Riscatto riscatto(Utente utente, Premio premio, int puntiSpesi,
                                    LocalDateTime quando) {
        Riscatto riscatto = new Riscatto();
        imposta(riscatto, utente, "utente", "user");
        imposta(riscatto, premio, "premio");
        imposta(riscatto, puntiSpesi, "puntiSpesi", "punti", "costoPunti");
        imposta(riscatto, quando, "timestamp", "data", "dataRiscatto", "creatoIl");
        imposta(riscatto, "IN_ATTESA", "stato", "status");
        return riscatto;
    }

    public static PollutionData rilevamento(long co2, long energia, long rifiuti,
                                            LocalDateTime quando) {
        PollutionData dato = new PollutionData();
        dato.setCo2Emissions(BigInteger.valueOf(co2));
        dato.setEnergyConsumption(BigInteger.valueOf(energia));
        dato.setWasteProduced(BigInteger.valueOf(rifiuti));
        dato.setTimestamp(quando);
        return dato;
    }

    // ------------------------------------------------------------------
    // Lettura/scrittura tollerante di proprieta' (Map, record, DTO, entita')
    // ------------------------------------------------------------------

    /**
     * Legge una proprieta' da una Map, da un record/DTO (accessor o getter)
     * o da un'entita'. Utile quando il backend passa da Map a DTO.
     */
    public static Object valore(Object oggetto, String... nomi) {
        if (oggetto == null) {
            return null;
        }
        if (oggetto instanceof java.util.Map<?, ?> mappa) {
            for (String nome : nomi) {
                if (mappa.containsKey(nome)) {
                    return mappa.get(nome);
                }
            }
            return null;
        }
        for (String nome : nomi) {
            for (String metodo : List.of(nome,
                    "get" + capitalizza(nome), "is" + capitalizza(nome))) {
                try {
                    Method m = oggetto.getClass().getMethod(metodo);
                    return m.invoke(oggetto);
                } catch (NoSuchMethodException e) {
                    // prova il prossimo nome
                } catch (Exception e) {
                    throw new IllegalStateException("Lettura " + metodo + " fallita", e);
                }
            }
            Field campo = cercaCampo(oggetto.getClass(), nome);
            if (campo != null) {
                try {
                    campo.setAccessible(true);
                    return campo.get(oggetto);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Lettura campo " + nome + " fallita", e);
                }
            }
        }
        return null;
    }

    public static int valoreIntero(Object oggetto, String... nomi) {
        Object valore = valore(oggetto, nomi);
        if (valore instanceof Number numero) {
            return numero.intValue();
        }
        if (valore instanceof Enum<?> enumerazione) {
            return enumerazione.ordinal() + 1;
        }
        throw new AssertionError("Valore intero non trovato per " + Arrays.toString(nomi)
                + " in " + oggetto);
    }

    /**
     * Imposta la prima proprieta' esistente tra {@code nomi} (setter o campo),
     * convertendo il valore se serve (String -&gt; enum, int -&gt; enum/String).
     * Se nessuna proprieta' esiste, non fa nulla: la fixture resta valida
     * anche se il campo non e' ancora stato introdotto.
     */
    public static void imposta(Object oggetto, Object valore, String... nomi) {
        for (String nome : nomi) {
            String setter = "set" + capitalizza(nome);
            for (Method metodo : oggetto.getClass().getMethods()) {
                if (metodo.getName().equals(setter) && metodo.getParameterCount() == 1) {
                    Object convertito = converti(valore, metodo.getParameterTypes()[0]);
                    if (convertito != null || valore == null) {
                        try {
                            metodo.invoke(oggetto, convertito);
                            return;
                        } catch (Exception e) {
                            throw new IllegalStateException("Setter " + setter + " fallito", e);
                        }
                    }
                }
            }
            Field campo = cercaCampo(oggetto.getClass(), nome);
            if (campo != null) {
                Object convertito = converti(valore, campo.getType());
                if (convertito != null || valore == null) {
                    try {
                        campo.setAccessible(true);
                        campo.set(oggetto, convertito);
                        return;
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException("Scrittura campo " + nome + " fallita", e);
                    }
                }
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object converti(Object valore, Class<?> tipoDestinazione) {
        if (valore == null) {
            return null;
        }
        if (tipoDestinazione.isInstance(valore)) {
            return valore;
        }
        if (tipoDestinazione.isEnum()) {
            String nome = valore instanceof Number numero
                    ? null : valore.toString().toUpperCase();
            for (Object costante : tipoDestinazione.getEnumConstants()) {
                Enum<?> enumerazione = (Enum<?>) costante;
                if (nome != null && enumerazione.name().equals(nome)) {
                    return enumerazione;
                }
                if (valore instanceof Number numero
                        && enumerazione.ordinal() == numero.intValue() - 1) {
                    return enumerazione;
                }
            }
            Object[] costanti = tipoDestinazione.getEnumConstants();
            return costanti.length > 0 ? costanti[0] : null;
        }
        if (tipoDestinazione == String.class) {
            return valore.toString();
        }
        if (valore instanceof Number numero) {
            if (tipoDestinazione == int.class || tipoDestinazione == Integer.class) {
                return numero.intValue();
            }
            if (tipoDestinazione == long.class || tipoDestinazione == Long.class) {
                return numero.longValue();
            }
        }
        if (tipoDestinazione == boolean.class || tipoDestinazione == Boolean.class) {
            return Boolean.valueOf(valore.toString());
        }
        return null;
    }

    private static Field cercaCampo(Class<?> classe, String nome) {
        Class<?> corrente = classe;
        while (corrente != null && corrente != Object.class) {
            try {
                return corrente.getDeclaredField(nome);
            } catch (NoSuchFieldException e) {
                corrente = corrente.getSuperclass();
            }
        }
        return null;
    }

    private static String capitalizza(String nome) {
        return nome.isEmpty() ? nome
                : Character.toUpperCase(nome.charAt(0)) + nome.substring(1);
    }
}
