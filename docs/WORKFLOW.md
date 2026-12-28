# Workflow di sviluppo

Nello spirito di **superpowers** (voce 95): piano, test prima del codice,
revisione a ogni feature. Vale per chiunque tocchi il progetto, persone
o agenti.

## 1. Piano

- Parti da un'issue (template bug/feature) o da una voce dell'elenco
  migliorie. Scrivi in poche righe: obiettivo, cosa cambia per l'utente,
  file toccati, rischi.
- Se la modifica tocca API, DB o sicurezza, dichiaralo nel piano:
  compatibilità `/api` + `/api/v1`, migrazione Flyway, impatto sui ruoli.

## 2. Test prima del codice

- Scrivi il test che descrive il nuovo comportamento e fallo fallire
  (rosso). Usa le fixture in `src/test/java/.../support/TestFixtures.java`
  invece di duplicare dati di esempio.
- Tipi di test disponibili:
  - unitari di servizio (`service/`, mock dei repository);
  - integrazione MockMvc (`integration/`, profilo `test` su H2);
  - repository su SQL Server vero (`repository/`, Testcontainers,
    si salta senza Docker);
  - frontend statico (`frontend/`), prestazioni (`performance/`).
- Poi implementa il minimo che fa passare il test (verde) e rifinisci
  (refactor) tenendo la suite verde: `./mvnw verify`.

## 3. Implementazione

- Branch dedicato (`feature/...`, `fix/...`), commit piccoli e descrittivi.
- Nessun segreto nel codice: solo variabili d'ambiente o placeholder.
- DTO alle API, errori in italiano, schema DB solo via Flyway.
- Aggiorna nella stessa PR: `CHANGELOG.md` ([Unreleased]), README/docs
  se cambiano API, configurazione o flussi.

## 4. Revisione

- Auto-revisione prima della PR: rileggi il diff, cerca codice morto
  (`./scripts/analizza-codice.sh`), controlla che i test coprano i casi
  limite (saldo insufficiente, stock esaurito, token scaduto…).
- PR con template compilato; la CI (quando attiva, vedi `docs/CI.md`)
  deve essere verde.
- Chi revisiona verifica: comportamento, test, sicurezza (ruoli, input),
  compatibilità, documentazione.

## 5. Rilascio

- Segui `docs/CHECKLIST-RILASCIO.md`: smoke test, changelog, tag con
  `./scripts/release.sh X.Y.Z`, backup prima del deploy in produzione.
