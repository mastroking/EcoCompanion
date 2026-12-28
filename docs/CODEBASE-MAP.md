# Mappa della codebase

Generata nello spirito di **Understand-Anything** (voce 93): orientarsi
tra pacchetti, dipendenze e flussi senza leggere tutto il codice.
Pacchetto base: `com.example.EcoCompanion`.

## Pacchetti

| Pacchetto | Contenuto | Dipende da |
| --- | --- | --- |
| *(root)* | `EcoCompanionApplication` (avvio) | Spring Boot |
| `config` | Swagger/OpenAPI, seed premi, `EcoProperties` (`eco.*`), cache | servizi, repository |
| `controller` | Endpoint REST `/api` + `/api/v1`, pagine | servizi, DTO, security |
| `DTO` | Oggetti di trasferimento richiesta/risposta | validazione Jakarta |
| `entity` | Entità JPA: `PollutionData`, `PollutionStats`, `Premio`, `Riscatto`, `MovimentoPunti` | `model` |
| `model` | `Utente` (entità utente con punti, livello, ruolo) | — |
| `repository` | Repository Spring Data JPA | `entity`, `model` |
| `security` | `SecurityConfig`, `JwtUtils`, `JwtAuthenticationFilter`, refresh/blacklist | repository, config |
| `service` | Logica: `PuntiService`, `StoricoPuntiService`, `PremioService`, `PollutionService`, `UtenteService` | repository, entity, config |
| `exception` | `GlobalExceptionHandler`, errori uniformi | controller |

Fuori da `src/main/java`:

| Percorso | Contenuto |
| --- | --- |
| `src/main/resources/static/` | Frontend: pagine HTML, `CSS/`, `js/` |
| `src/main/resources/db/` | Script SQL storici (schema ora con Flyway) |
| `src/main/resources/application*.yml` | Configurazione e profili dev/prod/staging |
| `src/test/java/...` | Test: `service`, `security`, `integration`, `repository`, `frontend`, `performance`, `support` (fixture) |
| `scripts/` | Smoke test, backup/restore, release, analisi codice |
| `docs/` | Questa documentazione |
| `Dockerfile`, `docker-compose.yml` | Immagine e stack locale app + SQL Server |

## Dipendenze tra livelli

```mermaid
flowchart LR
    controller --> service
    controller --> DTO
    controller --> security
    service --> repository
    service --> entity
    service --> config
    repository --> entity
    repository --> model
    entity --> model
    security --> repository
    exception --> controller
```

Regola pratica: i controller non parlano mai con i repository, i servizi
non conoscono HTTP, le entità non escono dalle API (solo DTO).

## Flussi chiave (dove guardare)

| Flusso | Entrata | Logica | Dati |
| --- | --- | --- | --- |
| Registrazione/login | `RegisterController`, `AuthController` | `UtenteService`, `JwtUtils` | `UtenteRepository` |
| Refresh/logout | `AuthController` | rotazione refresh, blacklist | repository token |
| Rilevamento e punti | `PollutionController` | `PollutionService` → `PuntiService` | `PollutionRepository`, movimenti |
| Saldo/storico/classifica | `PuntiController` | `StoricoPuntiService` | `UtenteRepository`, movimenti |
| Catalogo/riscatto/carrello | `PremioController` | `PremioService` | `PremioRepository`, `RiscattoRepository` |
| Admin premi | controller admin | `PremioService` | `PremioRepository` |

## Come aggiornare questa mappa

Quando aggiungi un pacchetto o sposti una responsabilità, aggiorna la
tabella nella stessa PR. Per un elenco automatico di codice morto e
duplicazioni: `./scripts/analizza-codice.sh` e `docs/CODICE-MORTO.md`.
