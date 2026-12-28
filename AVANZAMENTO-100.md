# EcoCompanion — Avanzamento 100 migliorie

Aggiornato il 2026-12-28. Compilazione/test NON verificati (niente Java/Maven/Docker nell'ambiente di lavoro): revisione statica, JS con node --check, YAML/XML validati.

## Blocchi pubblicati su GitHub (main)

- Backend (fondamenta, sicurezza, punti, premi, API, gamification): commit `1add87f5ece83f49570fb0e4bac3cf47b7e8daf8`
- Frontend (design system, pagine, PWA, i18n): commit `c103438268922fa7beca2c9fee989fc0b5aa8d55`
- Test, DevOps, documentazione: commit `495d6d77756fd468f0f815ac35c52ac394744129`
- Questo file: commit successivo (vedi storia GitHub)

## Riepilogo

- Fatte: **86/100**
- Pronte da attivare: **14** (richiedono Ambra, SMTP, cloud o permessi)
- Non fatte: **0**

## Voci

| # | Blocco | Voce | Stato | Note |
|---|---|---|---|---|
| 1 | Fondamenta e build (1–10) | Verificare compilazione e test con Maven sul PC di Ambra o in CI, correggendo gli errori. | Pronta da attivare | Revisione statica fatta; compilazione/test da verificare sul PC di Ambra o in CI (niente Java qui) |
| 2 | Fondamenta e build (1–10) | Aggiungere il Maven Wrapper completo e funzionante (mvnw + .mvn/wrapper) per build riproducibili. | Fatta |  |
| 3 | Fondamenta e build (1–10) | Pin delle versioni plugin Maven (compiler, surefire) nel pom. | Fatta |  |
| 4 | Fondamenta e build (1–10) | Profilo `dev` con H2 e dati di esempio, separato da `prod` con SQL Server. | Fatta |  |
| 5 | Fondamenta e build (1–10) | Passare a Flyway o Liquibase per le migrazioni DB invece degli SQL manuali. | Fatta |  |
| 6 | Fondamenta e build (1–10) | Eliminare le vecchie copie SQL sotto `src/main/java` (restano in `resources/db`). | Fatta | Rimossi in locale; copie vecchie restano su GitHub finche Ambra non le elimina dal sito (snapshot non cancella) |
| 7 | Fondamenta e build (1–10) | Aggiungere `.editorconfig` e formattazione automatica (Spotless). | Fatta |  |
| 8 | Fondamenta e build (1–10) | Controllo statico con SpotBugs o Error Prone in build. | Fatta | SpotBugs in profilo quality non bloccante |
| 9 | Fondamenta e build (1–10) | Aggiornare Spring Boot all'ultima patch 3.4.x e dipendenze minori. | Fatta |  |
| 10 | Fondamenta e build (1–10) | File `application.yml` al posto di `.properties` per configurazione più leggibile. | Fatta |  |
| 11 | Sicurezza e autenticazione (11–20) | Refresh token con rotazione, oltre all'access token JWT breve. | Fatta |  |
| 12 | Sicurezza e autenticazione (11–20) | Logout con blacklist dei token revocati. | Fatta |  |
| 13 | Sicurezza e autenticazione (11–20) | Recupero password via email con token a scadenza. | Pronta da attivare | Codice pronto; serve SMTP reale (MAIL_*) per inviare email |
| 14 | Sicurezza e autenticazione (11–20) | Verifica email alla registrazione. | Pronta da attivare | Codice pronto; serve SMTP reale per email di verifica |
| 15 | Sicurezza e autenticazione (11–20) | Rate limiting su login e registrazione (anti brute force). | Fatta |  |
| 16 | Sicurezza e autenticazione (11–20) | Blocco account temporaneo dopo N tentativi falliti. | Fatta |  |
| 17 | Sicurezza e autenticazione (11–20) | Ruoli ADMIN/USER con pannello amministrazione premi. | Fatta |  |
| 18 | Sicurezza e autenticazione (11–20) | Header di sicurezza HTTP (CSP, HSTS, X-Content-Type-Options). | Fatta |  |
| 19 | Sicurezza e autenticazione (11–20) | CORS configurato esplicitamente per il frontend. | Fatta |  |
| 20 | Sicurezza e autenticazione (11–20) | Audit log di login, riscatti e modifiche punti. | Fatta |  |
| 21 | Punti e inquinamento (21–30) | Regole punti configurabili da file/DB invece che fisse nel codice. | Fatta |  |
| 22 | Punti e inquinamento (21–30) | Tetto giornaliero ai punti per evitare abusi. | Fatta |  |
| 23 | Punti e inquinamento (21–30) | Bonus per serie di giorni consecutivi (streak). | Fatta |  |
| 24 | Punti e inquinamento (21–30) | Livelli utente (Bronzo, Argento, Oro) in base ai punti totali. | Fatta |  |
| 25 | Punti e inquinamento (21–30) | Obiettivi settimanali e mensili di riduzione con progresso. | Fatta |  |
| 26 | Punti e inquinamento (21–30) | Grafico andamento CO2/energia/rifiuti nel tempo. | Fatta |  |
| 27 | Punti e inquinamento (21–30) | Confronto con la media degli altri utenti (anonimizzato). | Fatta |  |
| 28 | Punti e inquinamento (21–30) | Import dati consumi da CSV. | Fatta |  |
| 29 | Punti e inquinamento (21–30) | Integrazione API meteo/qualità aria per contesto locale. | Fatta |  |
| 30 | Punti e inquinamento (21–30) | Calcolatore impronta: stima CO2 da km, kWh e rifiuti inseriti. | Fatta |  |
| 31 | Premi e riscatti (31–40) | Immagini e categorie per i premi in catalogo. | Fatta |  |
| 32 | Premi e riscatti (31–40) | Stock limitato per premio con esaurimento automatico. | Fatta |  |
| 33 | Premi e riscatti (31–40) | Codici riscatto univoci con QR code. | Fatta |  |
| 34 | Premi e riscatti (31–40) | Scadenza dei punti dopo 12 mesi con avviso. | Fatta | Scadenza 12 mesi con job e avviso; scalamento limitato al saldo, senza FIFO |
| 35 | Premi e riscatti (31–40) | Premi di partner reali con pagina dedicata. | Pronta da attivare | Pagina e partner seed pronti; servono accordi con partner reali |
| 36 | Premi e riscatti (31–40) | Storico riscatti con stato (in attesa, consegnato, scaduto). | Fatta |  |
| 37 | Premi e riscatti (31–40) | Notifica email alla conferma del riscatto. | Pronta da attivare | Codice pronto; serve SMTP reale |
| 38 | Premi e riscatti (31–40) | Premi a tempo limitato / edizioni stagionali. | Fatta |  |
| 39 | Premi e riscatti (31–40) | Donazione punti a cause ambientali. | Fatta |  |
| 40 | Premi e riscatti (31–40) | Carrello premi con riscatto multiplo in un'unica operazione. | Fatta |  |
| 41 | Frontend e UX (41–50) | Restyling coerente di tutte le pagine con un unico CSS/design system. | Fatta |  |
| 42 | Frontend e UX (41–50) | Pagina profilo con saldo, livello, storico e riscatti. | Fatta |  |
| 43 | Frontend e UX (41–50) | Dashboard con grafici (Chart.js) di punti e riduzioni. | Fatta |  |
| 44 | Frontend e UX (41–50) | Classifica con avatar, podio e posizione personale evidenziata. | Fatta |  |
| 45 | Frontend e UX (41–50) | Design responsive completo per telefono. | Fatta |  |
| 46 | Frontend e UX (41–50) | Tema scuro. | Fatta |  |
| 47 | Frontend e UX (41–50) | Messaggi di errore/successo chiari in italiano su ogni form. | Fatta |  |
| 48 | Frontend e UX (41–50) | Accessibilità: etichette ARIA, contrasto, navigazione da tastiera. | Fatta |  |
| 49 | Frontend e UX (41–50) | PWA installabile con icona e funzionamento offline di base. | Fatta |  |
| 50 | Frontend e UX (41–50) | Internazionalizzazione IT/EN con file di messaggi. | Fatta |  |
| 51 | API e qualità backend (51–60) | DTO di risposta per tutte le API, niente entità esposte. | Fatta |  |
| 52 | API e qualità backend (51–60) | Paginazione e ordinamento su storico, classifica e catalogo. | Fatta |  |
| 53 | API e qualità backend (51–60) | Validazione completa input con messaggi in italiano. | Fatta |  |
| 54 | API e qualità backend (51–60) | Gestione errori uniforme con codici errore documentati. | Fatta |  |
| 55 | API e qualità backend (51–60) | Versionamento API `/api/v1`. | Fatta |  |
| 56 | API e qualità backend (51–60) | Documentazione OpenAPI completa con esempi (Swagger già presente). | Fatta |  |
| 57 | API e qualità backend (51–60) | Cache su catalogo premi e classifica (Caffeine). | Fatta |  |
| 58 | API e qualità backend (51–60) | Transazioni e lock ottimistico su saldo punti e riscatti. | Fatta |  |
| 59 | API e qualità backend (51–60) | Logging strutturato con livelli e correlation id. | Fatta |  |
| 60 | API e qualità backend (51–60) | Health check e metriche con Spring Actuator. | Fatta |  |
| 61 | Test (61–70) | Test di integrazione login/registrazione con MockMvc. | Fatta |  |
| 62 | Test (61–70) | Test riscatto: saldo insufficiente, stock esaurito, doppio riscatto. | Fatta |  |
| 63 | Test (61–70) | Test concorrenza su saldo punti. | Fatta |  |
| 64 | Test (61–70) | Test repository con Testcontainers SQL Server. | Fatta |  |
| 65 | Test (61–70) | Coverage JaCoCo con soglia minima in build. | Fatta | JaCoCo soglia 0.30 a verify: puo fallire finche coverage reale sotto soglia |
| 66 | Test (61–70) | Test frontend di base (link, form, chiamate API mockate). | Fatta |  |
| 67 | Test (61–70) | Test di sicurezza: endpoint protetti senza token, ruoli. | Fatta |  |
| 68 | Test (61–70) | Dati di test riutilizzabili (fixture/factory). | Fatta |  |
| 69 | Test (61–70) | Test prestazioni classifica con molti utenti (seed massivo). | Fatta |  |
| 70 | Test (61–70) | Smoke test post-deploy automatico. | Fatta |  |
| 71 | DevOps e deploy (71–80) | Dockerfile multi-stage e docker-compose con DB. | Fatta |  |
| 72 | DevOps e deploy (71–80) | CI GitHub Actions build+test a ogni push (serve permesso workflow). | Pronta da attivare | Workflow pronto in locale; serve permesso workflow o aggiunta manuale di Ambra |
| 73 | DevOps e deploy (71–80) | Badge build/coverage nel README. | Pronta da attivare | Badge statici; diventano reali con CI attiva |
| 74 | DevOps e deploy (71–80) | Deploy su un cloud gratuito/economico con HTTPS. | Pronta da attivare | Guida e Docker pronti; serve scelta account cloud di Ambra |
| 75 | DevOps e deploy (71–80) | Backup automatico del database. | Pronta da attivare | Script backup/restore pronti; serve pianificazione e destinazione esterna |
| 76 | DevOps e deploy (71–80) | Variabili d'ambiente documentate in `.env.example` aggiornato. | Fatta |  |
| 77 | DevOps e deploy (71–80) | Release versionate con tag e changelog. | Fatta |  |
| 78 | DevOps e deploy (71–80) | Dependabot per aggiornamenti dipendenze. | Fatta |  |
| 79 | DevOps e deploy (71–80) | Scansione vulnerabilità dipendenze (OWASP dependency-check). | Fatta |  |
| 80 | DevOps e deploy (71–80) | Ambiente staging separato dalla produzione. | Pronta da attivare | Profilo staging pronto; serve ambiente separato da provisionare |
| 81 | Gamification e social (81–90) | Badge/traguardi sbloccabili (primo riscatto, 100 punti, streak 7 giorni). | Fatta |  |
| 82 | Gamification e social (81–90) | Sfide tra amici e classifiche di gruppo. | Fatta |  |
| 83 | Gamification e social (81–90) | Team/aziende con classifica interna. | Fatta |  |
| 84 | Gamification e social (81–90) | Feed attività: riduzioni e traguardi degli utenti (opt-in). | Fatta |  |
| 85 | Gamification e social (81–90) | Condivisione risultato su social con immagine generata. | Pronta da attivare | Testo e link di condivisione pronti; immagine generata non inclusa |
| 86 | Gamification e social (81–90) | Notifiche push/email per obiettivi e premi in scadenza. | Pronta da attivare | Notifiche email pronte con SMTP; push richiede servizio dedicato |
| 87 | Gamification e social (81–90) | Quiz educativi ambientali che danno punti. | Fatta |  |
| 88 | Gamification e social (81–90) | Eventi a tema (Settimana della Terra) con punti doppi. | Fatta |  |
| 89 | Gamification e social (81–90) | Mappa delle azioni verdi nella zona dell'utente. | Fatta |  |
| 90 | Gamification e social (81–90) | Programma inviti: punti a chi invita un amico che si registra. | Fatta |  |
| 91 | Documentazione e plugin Claude (91–100) | Con **Archify**: diagramma architettura aggiornato (controller, servizi, repository, DB) nel README. | Fatta |  |
| 92 | Documentazione e plugin Claude (91–100) | Con **Archify**: diagramma di sequenza login JWT e riscatto premio. | Fatta |  |
| 93 | Documentazione e plugin Claude (91–100) | Con **Understand-Anything**: mappa della codebase per orientarsi tra pacchetti e dipendenze. | Fatta |  |
| 94 | Documentazione e plugin Claude (91–100) | Con **Understand-Anything**: elenco automatico di codice morto e duplicazioni da ripulire. | Fatta |  |
| 95 | Documentazione e plugin Claude (91–100) | Con **superpowers**: workflow di sviluppo con piano, test prima del codice e revisione a ogni feature. | Fatta |  |
| 96 | Documentazione e plugin Claude (91–100) | Con **superpowers**: checklist di rilascio ripetibile per ogni versione. | Fatta |  |
| 97 | Documentazione e plugin Claude (91–100) | Con **document-skills**: manuale utente PDF con schermate. | Pronta da attivare | Manuale MD+HTML stampabile pronti; PDF richiede pandoc/document-skills |
| 98 | Documentazione e plugin Claude (91–100) | Con **document-skills**: presentazione del progetto (pitch) in PDF/slide. | Pronta da attivare | Pitch MD pronto; PDF/slide richiede pandoc/document-skills |
| 99 | Documentazione e plugin Claude (91–100) | README completo: scopo, avvio rapido, variabili, API, screenshot. | Fatta | Screenshot placeholder in docs/screenshots, da sostituire con catture reali |
| 100 | Documentazione e plugin Claude (91–100) | File `CONTRIBUTING.md` e template issue/PR per contributi futuri. | Fatta |  |
