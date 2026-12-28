# Contribuire a EcoCompanion

Grazie per l'interesse! Questa guida spiega come lavorare sul progetto
senza rompere niente. Il workflow completo è in `docs/WORKFLOW.md`, la
mappa del codice in `docs/CODEBASE-MAP.md`.

## Prerequisiti

- JDK 17
- Git
- (Solo per il profilo `prod`) SQL Server, oppure Docker per
  `docker compose up`

## Avvio in locale (senza SQL Server)

Il profilo `dev` usa H2 in memoria con dati di esempio:

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Su Windows usa `.\mvnw.cmd` e imposta la variabile con `$env:JWT_SECRET=...`.
L'app parte su <http://localhost:8080>, Swagger UI su
<http://localhost:8080/swagger-ui.html>.

## Prima di aprire una PR

1. Crea un branch da `main`: `feature/nome-breve` o `fix/nome-breve`.
2. Scrivi prima il test che descrive il comportamento (test-first, vedi
   `docs/WORKFLOW.md`), poi il codice.
3. Esegui tutta la suite:

   ```bash
   ./mvnw verify
   ```

   I test che richiedono Docker (Testcontainers SQL Server) si saltano da
   soli se Docker non è disponibile.
4. Aggiorna `CHANGELOG.md` sotto **[Unreleased]**.
5. Se cambi API o configurazione, aggiorna README e `docs/`.

## Regole del progetto

- **Nessun segreto nel repository**: password e chiavi solo da variabili
  d'ambiente (vedi tabella nel README). Nei test solo valori finti e
  dichiarati tali.
- **API**: DTO in ingresso/uscita, mai entità JPA esposte; le API vivono
  su `/api/v1` (con `/api` come compatibilità).
- **Database**: modifiche allo schema solo con migrazioni Flyway, niente
  SQL manuali sparsi.
- **Messaggi all'utente in italiano**, chiari e senza dettagli tecnici.
- **Commit piccoli e descrittivi**, in italiano o inglese, imperativo
  (es. `Aggiunge tetto giornaliero ai punti`).

## Issue e PR

- Bug e proposte: usa i template in `.github/ISSUE_TEMPLATE/`.
- PR: compila il template (cosa cambia, checklist, come verificarla).
  Una PR = un cambiamento coerente; le PR enormi vengono rimandate indietro.

## Release

Solo chi mantiene il progetto: segui `docs/CHECKLIST-RILASCIO.md` e
`./scripts/release.sh X.Y.Z`.
