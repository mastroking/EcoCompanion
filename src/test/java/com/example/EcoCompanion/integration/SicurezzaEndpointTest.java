package com.example.EcoCompanion.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Sicurezza degli endpoint (voce 67): senza token 401, token non valido
 * 401, utente con ruolo USER sugli endpoint ADMIN 403, health pubblico.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SicurezzaEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void endpointProtettiSenzaTokenDanno401() throws Exception {
        List<List<String>> protetti = List.of(
                AuthTestSupport.PERCORSI_SALDO,
                List.of("/api/v1/punti/storico", "/api/punti/storico"),
                List.of("/api/v1/premi/miei-riscatti", "/api/premi/miei-riscatti"));
        for (List<String> percorsi : protetti) {
            MvcResult risultato = AuthTestSupport.getCandidati(mockMvc, percorsi, null);
            assertEquals(401, risultato.getResponse().getStatus(),
                    "senza token " + percorsi + " deve dare 401, ha dato "
                            + risultato.getResponse().getStatus());
        }
    }

    @Test
    void tokenNonValidoDa401() throws Exception {
        MvcResult risultato = AuthTestSupport.getCandidati(
                mockMvc, AuthTestSupport.PERCORSI_SALDO, "token-non-valido");
        assertEquals(401, risultato.getResponse().getStatus());
    }

    @Test
    void utenteNormaleSuEndpointAdminDa403() throws Exception {
        AuthTestSupport.Tokens tokens = AuthTestSupport.registraELogin(mockMvc);

        // Candidati ADMIN: gestione premi / utenti, su /api/v1 e /api.
        // Corpo valido, cosi' un eventuale 400 di validazione non maschera
        // il controllo di ruolo.
        String corpoPremio = """
                {"nome":"Premio test","descrizione":"desc","costoPunti":10,
                 "disponibilita":1,"stock":1,"categoria":"GENERALE","partner":"test"}
                """;
        List<String> candidatiPost = List.of(
                "/api/v1/admin/premi", "/api/admin/premi", "/api/v1/premi", "/api/premi");
        for (String percorso : candidatiPost) {
            MvcResult risultato = AuthTestSupport.postJson(
                    mockMvc, List.of(percorso), corpoPremio, tokens.accessToken());
            int stato = risultato.getResponse().getStatus();
            if (stato == 403) {
                return; // ruolo USER correttamente respinto da un endpoint ADMIN
            }
            if (stato != 404 && stato != 405) {
                fail("Un utente USER non deve poter usare " + percorso
                        + " (atteso 403, ricevuto " + stato + ")");
            }
        }
        // Ultimo candidato: elenco utenti admin in lettura.
        MvcResult utenti = AuthTestSupport.getCandidati(mockMvc,
                List.of("/api/v1/admin/utenti", "/api/admin/utenti"), tokens.accessToken());
        if (utenti.getResponse().getStatus() == 403) {
            return;
        }
        fail("Nessun endpoint ADMIN trovato tra i candidati: verificare che il "
                + "pannello amministrazione (ruolo ADMIN) sia esposto");
    }

    @Test
    void healthCheckPubblicoRisponde200() throws Exception {
        MvcResult risultato = AuthTestSupport.getCandidati(mockMvc, List.of("/actuator/health"), null);
        assertEquals(200, risultato.getResponse().getStatus(),
                "actuator health: " + risultato.getResponse().getContentAsString());
    }
}
