package com.example.EcoCompanion.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static com.example.EcoCompanion.integration.AuthTestSupport.PERCORSI_LOGIN;
import static com.example.EcoCompanion.integration.AuthTestSupport.PERCORSI_LOGOUT;
import static com.example.EcoCompanion.integration.AuthTestSupport.PERCORSI_REFRESH;
import static com.example.EcoCompanion.integration.AuthTestSupport.PERCORSI_SALDO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integrazione auth con MockMvc (voce 61): registrazione, login JSON
 * {accessToken, refreshToken}, refresh con rotazione, logout con
 * blacklist, 401 senza token / con credenziali sbagliate.
 *
 * <p>Gira sul profilo {@code test} (H2, vedi application-test.yml): non
 * serve SQL Server. Ogni test registra un utente univoco, cosi' i test
 * sono indipendenti dall'ordine e dai dati di seed.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registrazioneELoginRestituisconoAccessERefreshToken() throws Exception {
        AuthTestSupport.Tokens tokens = AuthTestSupport.registraELogin(mockMvc);
        assertNotNull(tokens.accessToken());
        assertNotNull(tokens.refreshToken());
        assertNotEquals(tokens.accessToken(), tokens.refreshToken());

        // L'access token apre un endpoint protetto.
        MvcResult saldo = AuthTestSupport.getCandidati(mockMvc, PERCORSI_SALDO, tokens.accessToken());
        assertEquals(200, saldo.getResponse().getStatus(),
                "saldo con token valido: " + saldo.getResponse().getContentAsString());
    }

    @Test
    void loginConPasswordSbagliataDa401() throws Exception {
        String username = AuthTestSupport.usernameUnivoco();
        AuthTestSupport.registra(mockMvc, username, "Password-di-test-1");

        MvcResult risultato = AuthTestSupport.postJson(mockMvc, PERCORSI_LOGIN,
                "{\"username\":\"%s\",\"password\":\"password-sbagliata\"}".formatted(username),
                null);
        assertEquals(401, risultato.getResponse().getStatus());
    }

    @Test
    void refreshRuotaIlTokenEIlVecchioNonValePiu() throws Exception {
        AuthTestSupport.Tokens tokens = AuthTestSupport.registraELogin(mockMvc);

        MvcResult refresh = AuthTestSupport.postJson(mockMvc, PERCORSI_REFRESH,
                "{\"refreshToken\":\"%s\"}".formatted(tokens.refreshToken()), null);
        assertEquals(200, refresh.getResponse().getStatus(),
                "refresh: " + refresh.getResponse().getContentAsString());
        JsonNode json = AuthTestSupport.jsonDi(refresh);
        String nuovoRefresh = AuthTestSupport.testo(json, "refreshToken");
        assertNotNull(AuthTestSupport.testo(json, "accessToken"));
        assertNotNull(nuovoRefresh);
        assertNotEquals(tokens.refreshToken(), nuovoRefresh,
                "il refresh token deve ruotare a ogni uso");

        // Riuso del vecchio refresh token: rifiutato.
        MvcResult riuso = AuthTestSupport.postJson(mockMvc, PERCORSI_REFRESH,
                "{\"refreshToken\":\"%s\"}".formatted(tokens.refreshToken()), null);
        assertEquals(401, riuso.getResponse().getStatus(),
                "il vecchio refresh token non deve piu' valere");
    }

    @Test
    void logoutRevocaAccessERefreshToken() throws Exception {
        AuthTestSupport.Tokens tokens = AuthTestSupport.registraELogin(mockMvc);

        MvcResult logout = AuthTestSupport.postJson(mockMvc, PERCORSI_LOGOUT,
                "{\"refreshToken\":\"%s\"}".formatted(tokens.refreshToken()),
                tokens.accessToken());
        int statoLogout = logout.getResponse().getStatus();
        assertTrue(statoLogout == 200 || statoLogout == 204,
                "logout: HTTP " + statoLogout);

        // Access token in blacklist: l'endpoint protetto risponde 401.
        MvcResult saldo = AuthTestSupport.getCandidati(mockMvc, PERCORSI_SALDO, tokens.accessToken());
        assertEquals(401, saldo.getResponse().getStatus(),
                "dopo il logout l'access token deve essere revocato");

        // Anche il refresh token non deve piu' funzionare.
        MvcResult refresh = AuthTestSupport.postJson(mockMvc, PERCORSI_REFRESH,
                "{\"refreshToken\":\"%s\"}".formatted(tokens.refreshToken()), null);
        assertEquals(401, refresh.getResponse().getStatus());
    }

    @Test
    void endpointProtettoSenzaTokenDa401() throws Exception {
        MvcResult saldo = AuthTestSupport.getCandidati(mockMvc, PERCORSI_SALDO, null);
        assertEquals(401, saldo.getResponse().getStatus());
    }
}
