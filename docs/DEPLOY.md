# Deploy di EcoCompanion

Voci 71 e 74–76, 80: Docker, cloud con HTTPS, staging, backup, variabili.

## Opzioni di deploy

| Opzione | Adatta a | Note |
| --- | --- | --- |
| Docker Compose su una VPS | Produzione economica, controllo totale | `docker-compose.yml` include app + SQL Server; HTTPS con reverse proxy (sotto) |
| Piattaforma container (Fly.io, Render, Railway…) | Deploy rapido da immagine Docker | SQL Server va ospitato a parte o sostituito; imposta le variabili d'ambiente dalla dashboard |
| VM con jar + SQL Server esistente | Se hai già un server Windows/SQL Server | `./mvnw package`, poi `java -jar` con profilo `prod` |
| Solo locale (profilo `dev`, H2) | Sviluppo e demo | Nessun DB da installare: vedi README |

SQL Server è il vincolo principale: molte piattaforme gratuite offrono
Postgres/MySQL ma non SQL Server. Se il costo diventa un problema, la
migrazione a Postgres è un lavoro a sé (dialetto JPA quasi indolore,
migrazioni Flyway da riscrivere).

## Deploy con Docker Compose

```bash
cp .env.example .env   # compila DB_PASSWORD, SPRING_SECURITY_USER_PASSWORD, JWT_SECRET
docker compose up --build -d
./scripts/smoke-test.sh http://localhost:8080
```

Lo stack crea il database `EcoCompanionDB` (servizio `db-init`), applica
le migrazioni Flyway all'avvio dell'app e attende gli healthcheck.
La porta del DB è legata a `127.0.0.1`: non esporla su Internet.

## HTTPS

L'app parla HTTP sulla 8080: in produzione mettila dietro un reverse
proxy che termina TLS. Esempio con Caddy (certificato automatico):

```caddyfile
eco.example.it {
    reverse_proxy localhost:8080
}
```

Alternative equivalenti: nginx + certbot, Traefik, o il TLS integrato
della piattaforma cloud. Con HTTPS attivo verifica che gli header di
sicurezza (HSTS in particolare) siano presenti e che i cookie/token non
viaggino mai in chiaro.

## Ambiente di staging (voce 80)

- Stesso stack di produzione, profilo `staging`, database separato
  (`EcoCompanionDB_staging` o istanza dedicata) e `JWT_SECRET` diverso.
- Dati di esempio o copia anonimizzata della produzione, mai dati veri
  degli utenti.
- Ogni release passa prima da staging: deploy, `./scripts/smoke-test.sh
  <url-staging>`, poi produzione (vedi `docs/CHECKLIST-RILASCIO.md`).

## Variabili d'ambiente

Tabella completa nel [README](../README.md#variabili-dambiente). In
sintesi per `prod`/`staging` servono: `SPRING_PROFILES_ACTIVE`,
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`SPRING_SECURITY_USER_PASSWORD`, `JWT_SECRET` ed eventualmente le
`MAIL_*` per le email. `.env.example` è il modello da copiare in `.env`;
se aggiungi una variabile nuova, aggiorna entrambi e la tabella.

## Backup e restore (voce 75)

Script: `scripts/backup-db.sh` e `scripts/restore-db.sh` (richiedono
`sqlcmd` e `DB_PASSWORD` nell'ambiente).

```bash
DB_PASSWORD=... ./scripts/backup-db.sh ./backups
DB_PASSWORD=... ./scripts/restore-db.sh EcoCompanionDB-20261228-120000.bak
```

Con Docker Compose, `sqlcmd` è dentro il container `db`:

```bash
docker compose exec db /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa \
  -P "$DB_PASSWORD" -C \
  -Q "BACKUP DATABASE [EcoCompanionDB] TO DISK = N'/var/opt/mssql/backup.bak' WITH INIT, COMPRESSION;"
docker compose cp db:/var/opt/mssql/backup.bak ./backups/
```

Buone pratiche:

- Backup automatico giornaliero (cron/systemd timer) + copia fuori dal
  server (altro disco o object storage).
- Prova il restore su staging almeno una volta: un backup mai provato
  non è un backup.
- Prima di ogni deploy in produzione: backup fresco (checklist di rilascio).

## Smoke test post-deploy (voce 70)

```bash
ECO_USERNAME=<utente-di-controllo> ECO_PASSWORD=... \
  ./scripts/smoke-test.sh https://eco.example.it
```

Verifica health, catalogo premi, login e saldo. Esce con codice ≠ 0 al
primo controllo fallito: adatto a essere agganciato alla pipeline.
