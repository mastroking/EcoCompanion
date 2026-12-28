# Architettura di EcoCompanion

Documento generato nello spirito di **Archify** (voci 91–92): diagrammi
Mermaid versionati insieme al codice. Se cambi un componente, aggiorna
questo file nella stessa PR.

## Vista d'insieme

```mermaid
flowchart TB
    subgraph Client
        Pagine["Pagine statiche HTML/CSS/JS<br/>src/main/resources/static"]
    end

    subgraph Sicurezza
        FiltroJWT["JwtAuthenticationFilter"]
        Config["SecurityConfig<br/>header, CORS, ruoli USER/ADMIN"]
        Jwt["JwtUtils<br/>access token"]
        Refresh["Refresh token con rotazione<br/>+ blacklist al logout"]
    end

    subgraph API["Controller REST (/api e /api/v1, DTO)"]
        Auth["Auth / Register"]
        Pollution["Pollution"]
        Punti["Punti"]
        Premi["Premi / Admin premi"]
    end

    subgraph Servizi
        PuntiService["PuntiService<br/>regole eco.*, tetto, streak, livelli"]
        Storico["StoricoPuntiService<br/>saldo, storico, classifica"]
        PremioService["PremioService<br/>catalogo, riscatto, carrello, donazione"]
        PollutionService["PollutionService<br/>rilevamenti e statistiche"]
        UtenteService["UtenteService"]
    end

    subgraph Dati
        Repo["Repository Spring Data JPA"]
        DB[("SQL Server / H2<br/>Flyway in prod")]
    end

    Pagine -->|Bearer JWT| FiltroJWT
    Config --- FiltroJWT
    FiltroJWT --> Jwt
    Auth --> Refresh
    FiltroJWT --> API
    Pollution --> PollutionService
    PollutionService --> PuntiService
    Punti --> Storico
    Premi --> PremioService
    Auth --> UtenteService
    Servizi --> Repo
    Repo --> DB
```

## Componenti

| Livello | Responsabilità | Note |
| --- | --- | --- |
| Frontend statico | Pagine, form, chiamate API con Bearer token | Nessun framework: HTML/CSS/JS in `static/` |
| Sicurezza | Autenticazione JWT, refresh con rotazione, blacklist logout, ruoli `USER`/`ADMIN`, header di sicurezza, CORS, rate limiting | Access token breve, refresh ruotato a ogni uso |
| Controller | Endpoint REST versionati `/api/v1` (+ `/api`), DTO in/out, validazione in italiano, errori uniformi | Mai entità JPA esposte |
| Servizi | Regole di business: punti, premi, rilevamenti, storico | Transazioni e lock ottimistico su saldo/stock |
| Repository | Accesso dati Spring Data JPA, paginazione | Query derivate + `@Query` dove serve |
| Database | SQL Server in prod/staging, H2 in dev/test | Schema con Flyway in prod |
| Configurazione | `EcoProperties` (`eco.*`), profili dev/prod/staging | Segreti solo da variabili d'ambiente |
| Osservabilità | Actuator health/info, logging strutturato con correlation id, audit log | Health usato da Docker e smoke test |

## Flussi principali

Login/refresh/logout e riscatto premio: diagrammi di sequenza nel
[README](../README.md#sequenza-login-con-refresh-token).

Assegnazione punti:

```mermaid
sequenceDiagram
    actor U as Utente
    participant API as POST /api/v1/pollution
    participant PS as PollutionService
    participant Punti as PuntiService
    participant DB as Database

    U->>API: rilevamento CO2 / energia / rifiuti
    API->>PS: registra rilevamento
    PS->>DB: ultimo rilevamento dell'utente
    PS->>Punti: calcola punti (riduzione %, tetto giornaliero, streak)
    Punti-->>PS: punti guadagnati e nuovo livello
    PS->>DB: salva rilevamento, movimento punti, saldo aggiornato
    API-->>U: punti guadagnati, saldo, livello
```

## Decisioni e vincoli

- **Monolite Spring Boot**: un solo deployable, adatto alla scala del
  progetto; i confini tra pacchetti restano netti per un'eventuale
  separazione futura.
- **Punti come movimenti**: ogni variazione è un `MovimentoPunti`
  (guadagno, riscatto, donazione, scadenza), così saldo e storico sono
  auditabili.
- **Compatibilità API**: `/api` e `/api/v1` coesistono; le novità vanno
  su `/api/v1`.
- **Nessun segreto nel repo**: configurazione sensibile da ambiente
  (tabella nel README).
