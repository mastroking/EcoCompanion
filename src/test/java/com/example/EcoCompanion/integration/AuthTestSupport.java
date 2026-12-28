package com.example.EcoCompanion.integration;

import com.example.EcoCompanion.support.TestFixtures;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Helper condiviso dai test di integrazione auth/sicurezza (voci 61 e 67).
 *
 * <p>Le API vivono sia su {@code /api} sia su {@code /api/v1}: gli helper
 * provano i percorsi candidati in ordine e usano il primo che non risponde
 * 404, cosi' i test reggono la migrazione di versionamento.</p>
 *
 * <p>Contratto atteso: login JSON {@code {accessToken, refreshToken}},
 * refresh con rotazione, logout con blacklist dell'access token.</p>
 */
final class AuthTestSupport {

    static final List<String> PERCORSI_REGISTRAZIONE = List.of(
            "/api/v1/auth/register", "/api/v1/register", "/api/auth/register", "/api/register");
    static final List<String> PERCORSI_LOGIN = List.of(
            "/api/v1/auth/login", "/api/auth/login");
    static final List<String> PERCORSI_REFRESH = List.of(
            "/api/v1/auth/refresh", "/api/auth/refresh");
    static final List<String> PERCORSI_LOGOUT = List.of(
            "/api/v1/auth/logout", "/api/auth/logout");
    static final List<String> PERCORSI_SALDO = List.of(
            "/api/v1/punti/saldo", "/api/punti/saldo");

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final AtomicInteger CONTATORE = new AtomicInteger();

    private AuthTestSupport() {
    }

    record Tokens(String username, String password, String accessToken, String refreshToken) {
    }

    static String usernameUnivoco() {
        return "utente-test-" + System.nanoTime() + "-" + CONTATORE.incrementAndGet();
    }

    /** Registra un nuovo utente univoco e fa login: restituisce i token. */
    static Tokens registraELogin(MockMvc mockMvc) throws Exception {
        String username = usernameUnivoco();
        String password = "Password-di-test-1";
        registra(mockMvc, username, password);
        return login(mockMvc, username, password);
    }

    static MvcResult registra(MockMvc mockMvc, String username, String password) throws Exception {
        String corpo = """
                {
                  "username": "%s",
                  "email": "%s@example.test",
                  "password": "%s",
                  "nome": "Nome",
                  "cognome": "Cognome",
                  "dataNascita": "1990-01-01",
                  "genere": "F",
                  "codiceFiscale": "%s"
                }
                """.formatted(username, username, password,
                TestFixtures.codiceFiscaleFinto(username.hashCode()));
        MvcResult risultato = postJson(mockMvc, PERCORSI_REGISTRAZIONE, corpo, null);
        int stato = risultato.getResponse().getStatus();
        assertTrue(stato == 200 || stato == 201,
                "Registrazione fallita: HTTP " + stato + " "
                        + risultato.getResponse().getContentAsString());
        return risultato;
    }

    static Tokens login(MockMvc mockMvc, String username, String password) throws Exception {
        MvcResult risultato = postJson(mockMvc, PERCORSI_LOGIN,
                "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password), null);
        int stato = risultato.getResponse().getStatus();
        assertTrue(stato == 200, "Login fallito: HTTP " + stato + " "
                + risultato.getResponse().getContentAsString());
        JsonNode json = JSON.readTree(risultato.getResponse().getContentAsString());
        String access = testo(json, "accessToken");
        String refresh = testo(json, "refreshToken");
        if (access == null || refresh == null) {
            fail("Il login deve restituire JSON {accessToken, refreshToken}, ricevuto: " + json);
        }
        return new Tokens(username, password, access, refresh);
    }

    static String testo(JsonNode json, String campo) {
        JsonNode nodo = json == null ? null : json.get(campo);
        return nodo == null || nodo.isNull() ? null : nodo.asText();
    }

    static JsonNode jsonDi(MvcResult risultato) throws Exception {
        return JSON.readTree(risultato.getResponse().getContentAsString());
    }

    /** POST JSON sul primo percorso candidato che non risponde 404. */
    static MvcResult postJson(MockMvc mockMvc, List<String> percorsi, String corpo,
                              String bearerToken) throws Exception {
        MvcResult ultimo = null;
        for (String percorso : percorsi) {
            MockHttpServletRequestBuilder richiesta = post(percorso)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(corpo == null ? "{}" : corpo);
            if (bearerToken != null) {
                richiesta.header("Authorization", "Bearer " + bearerToken);
            }
            ultimo = mockMvc.perform(richiesta).andReturn();
            if (ultimo.getResponse().getStatus() != 404) {
                return ultimo;
            }
        }
        return ultimo;
    }

    /** GET sul primo percorso candidato che non risponde 404. */
    static MvcResult getCandidati(MockMvc mockMvc, List<String> percorsi, String bearerToken)
            throws Exception {
        MvcResult ultimo = null;
        for (String percorso : percorsi) {
            MockHttpServletRequestBuilder richiesta = get(percorso);
            if (bearerToken != null) {
                richiesta.header("Authorization", "Bearer " + bearerToken);
            }
            ultimo = mockMvc.perform(richiesta).andReturn();
            if (ultimo.getResponse().getStatus() != 404) {
                return ultimo;
            }
        }
        return ultimo;
    }
}
