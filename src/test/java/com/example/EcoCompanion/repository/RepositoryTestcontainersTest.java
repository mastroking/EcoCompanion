package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Repository su SQL Server vero via Testcontainers (voce 64).
 *
 * <p>{@code disabledWithoutDocker = true}: senza Docker il test viene
 * saltato (non fallisce), cosi' la suite resta verde sul PC di sviluppo e
 * gira per intero in CI dove Docker e' disponibile.</p>
 *
 * <p>Richiede nel pom (scope test): {@code org.testcontainers:junit-jupiter}
 * e {@code org.testcontainers:mssqlserver}.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class RepositoryTestcontainersTest {

    @Container
    static final MSSQLServerContainer<?> SQL_SERVER =
            new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
                    .acceptLicense();

    @DynamicPropertySource
    static void proprietaDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SQL_SERVER::getJdbcUrl);
        registry.add("spring.datasource.username", SQL_SERVER::getUsername);
        registry.add("spring.datasource.password", SQL_SERVER::getPassword);
        registry.add("spring.datasource.driver-class-name",
                () -> "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        // Schema creato da Hibernate per il test; in produzione lo crea Flyway.
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired
    private UtenteRepository utenteRepository;

    @Test
    void salvaERileggeUtenteSuSqlServer() {
        Utente utente = TestFixtures.utenteSeed(9_001, 42);
        utenteRepository.saveAndFlush(utente);

        Optional<Utente> riletto = utenteRepository.findByUsername(utente.getUsername());
        assertTrue(riletto.isPresent(), "utente non trovato su SQL Server");
        assertEquals(42, riletto.get().getPuntiEcologici());
        assertEquals(utente.getEmail(), riletto.get().getEmail());
    }
}
