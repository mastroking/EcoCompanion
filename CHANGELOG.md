# Changelog

Tutte le modifiche rilevanti di EcoCompanion sono documentate qui.
Il formato segue [Keep a Changelog](https://keepachangelog.com/it/1.1.0/)
e il versionamento è [SemVer](https://semver.org/lang/it/).
Per rilasciare una versione: `./scripts/release.sh X.Y.Z`
(vedi anche `docs/CHECKLIST-RILASCIO.md`).

## [Unreleased]

### Aggiunto

- Le **100 migliorie** (elenco completo in
  `100-migliorie-ecocompanion.md`), in lavorazione per blocchi:
  - *Fondamenta e build (1–10)*: Maven Wrapper, profili `dev` (H2) /
    `prod` (SQL Server + Flyway) / `staging`, Spring Boot 3.4.5,
    configurazione YAML, controlli statici.
  - *Sicurezza e autenticazione (11–20)*: refresh token con rotazione,
    logout con blacklist, recupero password, verifica email, rate
    limiting, blocco account, ruoli `USER`/`ADMIN`, header di sicurezza,
    CORS esplicito, audit log.
  - *Punti e inquinamento (21–30)*: regole configurabili (`eco.*`),
    tetto giornaliero, streak, livelli, obiettivi, grafici, confronto
    con la media, import CSV, contesto meteo/aria, calcolatore impronta.
  - *Premi e riscatti (31–40)*: categorie e immagini, stock, codici con
    QR, scadenza punti, partner, storico riscatti, notifiche, premi a
    tempo, donazione punti, carrello.
  - *Frontend e UX (41–50)*: design system unico, profilo, dashboard,
    classifica con podio, responsive, tema scuro, messaggi in italiano,
    accessibilità, PWA, i18n IT/EN.
  - *API e qualità backend (51–60)*: DTO ovunque, paginazione,
    validazione, errori uniformi, versionamento `/api/v1`, OpenAPI,
    cache, transazioni e lock ottimistico, logging strutturato,
    Actuator health/info.
  - *Test (61–70)*: integrazione auth MockMvc, riscatto/carrello,
    concorrenza, Testcontainers SQL Server, JaCoCo, test frontend
    statico, sicurezza endpoint, fixture riutilizzabili, prestazioni
    classifica, smoke test post-deploy (`scripts/smoke-test.sh`).
  - *DevOps e deploy (71–80)*: Dockerfile multi-stage e
    docker-compose con SQL Server, CI GitHub Actions (workflow pronto,
    da attivare con permesso `workflow`), badge nel README, deploy con
    HTTPS, backup/restore (`scripts/backup-db.sh`,
    `scripts/restore-db.sh`), variabili documentate, release con tag
    (`scripts/release.sh`), Dependabot, scansione vulnerabilità,
    ambiente staging.
  - *Gamification e social (81–90)*: badge, sfide, team, feed, condivisione,
    notifiche, quiz, eventi, mappa azioni verdi, inviti.
  - *Documentazione (91–100)*: diagrammi Mermaid architettura e sequenze
    nel README, mappa della codebase, elenco codice morto, workflow di
    sviluppo, checklist di rilascio, manuale utente, pitch, README
    completo, `CONTRIBUTING.md` e template issue/PR.

### Modificato

- Login: la risposta diventa JSON `{accessToken, refreshToken}`
  (prima restituiva il solo token come testo).
- Le API sono disponibili anche sotto `/api/v1` oltre che `/api`.

## [0.1.0] - 2026-12-28

Prima versione funzionante pubblicata.

### Aggiunto

- Registrazione e login con JWT.
- Rilevamenti di inquinamento (CO2, energia, rifiuti) e punti ecologici:
  1 punto ogni 1% di riduzione rispetto al rilevamento precedente,
  fino a 100 punti per voce.
- Catalogo premi reali con riscatto, storico riscatti.
- Saldo, storico movimenti e classifica dei punti.
- Pagina `premi.html` con saldo, catalogo, riscatti, storico e classifica.
- Documentazione API con Swagger UI.
- Credenziali fuori dal codice: variabili d'ambiente
  (`DB_PASSWORD`, `SPRING_SECURITY_USER_PASSWORD`, `JWT_SECRET`).
- Test unitari per JWT, calcolo punti e storico/classifica.
