# EcoCompanion

<!-- Badge statici: diventano badge reali (stato build/coverage veri) appena
     la CI GitHub Actions viene attivata. Vedi docs/CI.md. -->
![Build](https://img.shields.io/badge/build-CI%20da%20attivare-lightgrey)
![Coverage](https://img.shields.io/badge/coverage-JaCoCo%20in%20CI-lightgrey)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-green)
![Licenza](https://img.shields.io/badge/licenza-MIT-blue)

Applicazione web Spring Boot che **premia chi riduce il proprio
inquinamento**: quando un nuovo rilevamento (CO2, consumo energetico,
rifiuti) migliora rispetto al precedente, l'utente guadagna **punti
ecologici** in proporzione alla riduzione ottenuta. I punti si accumulano
e possono essere **scambiati con premi reali** dal catalogo, donati a
cause ambientali o usati nel carrello premi.

> Stato: le 100 migliorie pianificate sono in lavorazione per blocchi
> (vedi `AVANZAMENTO-100.md` e `CHANGELOG.md`). La CI è pronta ma va
> attivata con il permesso `workflow` su GitHub: istruzioni in
> [`docs/CI.md`](docs/CI.md).

## Come funzionano i punti

- Ogni rilevamento viene confrontato con il precedente dello stesso utente.
- Per ogni voce migliorata si guadagna 1 punto ogni 1% di riduzione, fino
  a 100 punti per voce (CO2, energia, rifiuti). Regole configurabili con
  le proprietà `eco.*`, con tetto giornaliero, bonus per i giorni
  consecutivi (streak) e livelli (Bronzo, Argento, Oro).
- I movimenti sono registrati (`MovimentoPunti`): saldo, storico e
  classifica sono sempre ricostruibili.
- Dal catalogo si riscatta un premio (anche più d'uno con il carrello):
  i punti vengono scalati, lo stock diminuisce e il riscatto resta
  registrato con codice/QR e stato di consegna.

## Architettura

```mermaid
flowchart LR
    subgraph Client
        Browser["Browser<br/>pagine statiche + JS"]
    end
    subgraph App["EcoCompanion (Spring Boot 3.4.5, Java 17)"]
        Security["Spring Security<br/>JWT access + refresh<br/>ruoli USER/ADMIN"]
        Controllers["Controller REST<br/>/api e /api/v1, DTO"]
        Services["Servizi<br/>Punti, Premi, Pollution,<br/>Storico, Auth"]
        Repos["Repository<br/>Spring Data JPA"]
        Actuator["Actuator<br/>health / info"]
    end
    DB[("SQL Server (prod/staging)<br/>H2 (dev/test)<br/>migrazioni Flyway")]

    Browser -->|HTTPS, Bearer JWT| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repos
    Repos --> DB
    Browser -.->|health check| Actuator
```

Dettagli in [`docs/ARCHITETTURA.md`](docs/ARCHITETTURA.md) e mappa dei
pacchetti in [`docs/CODEBASE-MAP.md`](docs/CODEBASE-MAP.md).

### Sequenza: login con refresh token

```mermaid
sequenceDiagram
    actor U as Utente
    participant FE as Frontend
    participant API as API /api/v1/auth
    participant DB as Database

    U->>FE: username e password
    FE->>API: POST /login (JSON)
    API->>DB: verifica credenziali (hash)
    DB-->>API: utente e ruolo
    API-->>FE: {accessToken, refreshToken}
    FE->>API: GET /punti/saldo (Bearer accessToken)
    API-->>FE: saldo, livello, streak
    Note over FE,API: access token scaduto
    FE->>API: POST /refresh {refreshToken}
    API->>DB: ruota il refresh token (il vecchio non vale più)
    API-->>FE: {accessToken, refreshToken} nuovi
    U->>FE: logout
    FE->>API: POST /logout (Bearer + refreshToken)
    API->>DB: blacklist access token, revoca refresh
    API-->>FE: 200/204
```

### Sequenza: riscatto premio

```mermaid
sequenceDiagram
    actor U as Utente
    participant FE as Frontend (premi.html)
    participant API as API /api/v1/premi
    participant S as PremioService
    participant DB as Database

    U->>FE: sceglie un premio (o il carrello)
    FE->>API: POST /{id}/riscatta (Bearer)
    API->>S: riscatta(username, premioId)
    S->>DB: utente, saldo, premio, stock (transazione + lock)
    alt saldo insufficiente o stock esaurito
        S-->>API: errore di dominio
        API-->>FE: 400 con messaggio in italiano
    else ok
        S->>DB: scala punti e stock, crea riscatto e movimento punti
        S-->>API: riscatto con codice/QR e stato
        API-->>FE: 200, nuovo saldo
        FE-->>U: conferma e codice da presentare al partner
    end
```

## Avvio rapido (sviluppo, senza SQL Server)

Requisiti: JDK 17. Il profilo `dev` usa H2 in memoria con dati di esempio.

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Su Windows (PowerShell):

```powershell
$env:JWT_SECRET = "chiave-base64-di-almeno-256-bit"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

L'app parte su <http://localhost:8080>. Swagger UI:
<http://localhost:8080/swagger-ui.html>. Health:
<http://localhost:8080/actuator/health>.

## Avvio in produzione

Profilo `prod`: SQL Server + migrazioni Flyway. Con Docker (app + DB):

```bash
cp .env.example .env   # compila i valori veri, mai committare .env
docker compose up --build
```

Senza Docker: imposta le variabili qui sotto, crea il database
`EcoCompanionDB` su SQL Server ed esegui
`./mvnw spring-boot:run -Dspring-boot.run.profiles=prod`
(o il jar prodotto da `./mvnw package`). Guida completa, HTTPS, staging e
backup in [`docs/DEPLOY.md`](docs/DEPLOY.md).

## Variabili d'ambiente

Le credenziali non sono nel codice: arrivano dall'ambiente. In locale
puoi copiarle da `.env.example` in un file `.env` (mai committato).

| Variabile | Descrizione | Obbligatoria | Default |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Profilo: `dev` (H2), `prod` (SQL Server + Flyway), `staging` | no | `dev` in locale, `prod` in Docker |
| `DB_URL` | URL JDBC del database | prod | `jdbc:sqlserver://localhost:1433;databaseName=EcoCompanionDB;trustServerCertificate=true` |
| `DB_USERNAME` | Utente del database | prod | `EcoUser` (`sa` nel compose) |
| `DB_PASSWORD` | Password del database | prod | — |
| `SPRING_SECURITY_USER_PASSWORD` | Password dell'utente Spring Security `admin` | prod | — |
| `JWT_SECRET` | Chiave Base64 (almeno 256 bit) per firmare i JWT | sì | — |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` | Server SMTP per verifica email, recupero password e notifiche | solo se le email sono attive | — |

Le regole dei punti e gli altri parametri applicativi stanno nelle
proprietà `eco.*` di `application.yml` (tetto giornaliero, streak,
livelli, scadenza punti…), sovrascrivibili da ambiente secondo le
convenzioni Spring (es. `ECO_PUNTI_TETTOGIORNALIERO`).

## API principali

Base: `/api/v1` (gli stessi endpoint rispondono anche su `/api` per
compatibilità). Documentazione completa con esempi su Swagger UI.
Gli endpoint protetti richiedono `Authorization: Bearer <accessToken>`.

| Metodo e percorso | Descrizione | Auth |
| --- | --- | --- |
| `POST /api/v1/auth/register` | Registrazione nuovo utente | pubblica |
| `POST /api/v1/auth/login` | Login JSON, risponde `{accessToken, refreshToken}` | pubblica |
| `POST /api/v1/auth/refresh` | Nuova coppia di token, refresh con rotazione | refresh token |
| `POST /api/v1/auth/logout` | Logout: blacklist access token, revoca refresh | USER |
| `POST /api/v1/pollution` | Nuovo rilevamento CO2/energia/rifiuti, assegna i punti | USER |
| `GET /api/v1/pollution/stats` | Statistiche e andamento delle riduzioni | USER |
| `GET /api/v1/punti/saldo` | Saldo, livello e streak | USER |
| `GET /api/v1/punti/storico` | Storico movimenti punti (paginato) | USER |
| `GET /api/v1/punti/classifica` | Classifica utenti (paginata) | USER |
| `GET /api/v1/premi` | Catalogo premi (categoria, partner, stock) | pubblica/USER |
| `POST /api/v1/premi/{id}/riscatta` | Riscatta un premio, codice/QR | USER |
| `POST /api/v1/premi/carrello` | Riscatto multiplo dal carrello | USER |
| `POST /api/v1/premi/donazione` | Dona punti a una causa ambientale | USER |
| `GET /api/v1/premi/miei-riscatti` | I propri riscatti con stato | USER |
| `GET/POST /api/v1/admin/premi` | Gestione catalogo premi | ADMIN |
| `GET /actuator/health`, `/actuator/info` | Health check e informazioni | pubblica |

## Pagine

Servite da `src/main/resources/static/`:

- `/` — home
- pagina di login e pagina di registrazione
- `premi.html` — saldo, catalogo con riscatto e carrello, propri
  riscatti, storico e classifica
- profilo/dashboard con grafici, classifica con podio (in lavorazione
  nel blocco frontend)

Screenshot: vedi [`docs/screenshots/`](docs/screenshots/README.md)
(placeholder finché non vengono catturati dall'app in esecuzione).

## Test

```bash
./mvnw verify
```

Suite: unitari (JWT, punti, storico, riscatto/carrello, concorrenza),
integrazione MockMvc (auth, sicurezza endpoint), frontend statico,
prestazioni classifica con seed di 1000 utenti e repository su SQL
Server via Testcontainers (si salta da solo senza Docker).
Smoke test post-deploy: `./scripts/smoke-test.sh [BASE_URL]`.

## Documentazione

- [`docs/ARCHITETTURA.md`](docs/ARCHITETTURA.md) — componenti e flussi
- [`docs/CODEBASE-MAP.md`](docs/CODEBASE-MAP.md) — mappa pacchetti/dipendenze
- [`docs/CODICE-MORTO.md`](docs/CODICE-MORTO.md) — pulizie da fare
- [`docs/DEPLOY.md`](docs/DEPLOY.md) — cloud, HTTPS, staging, backup
- [`docs/CI.md`](docs/CI.md) — GitHub Actions e attivazione
- [`docs/WORKFLOW.md`](docs/WORKFLOW.md) — come si sviluppa una feature
- [`docs/CHECKLIST-RILASCIO.md`](docs/CHECKLIST-RILASCIO.md)
- [`docs/MANUALE-UTENTE.md`](docs/MANUALE-UTENTE.md) ·
  [`docs/PITCH.md`](docs/PITCH.md)
- [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`CHANGELOG.md`](CHANGELOG.md)

## Tecnologie

Java 17 · Spring Boot 3.4.5 (Web, Security, Data JPA, Validation,
Actuator) · JWT con refresh token · SQL Server (prod) / H2 (dev, test) ·
Flyway · Springdoc OpenAPI · Maven Wrapper · Docker · licenza MIT.
