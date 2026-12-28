# EcoCompanion

Applicazione web Spring Boot che premia chi riduce il proprio inquinamento.

## Obiettivo

EcoCompanion aiuta le persone a migliorare il proprio impatto ambientale:
quando un nuovo rilevamento (CO2, consumo energetico, rifiuti) migliora
rispetto al precedente, l'utente guadagna **punti ecologici** in proporzione
alla riduzione ottenuta. I punti accumulati possono poi essere **scambiati
con premi reali** dal catalogo, tramite riscatto.

## Come funzionano i punti

- Ogni rilevamento viene confrontato con il precedente dello stesso utente.
- Per ogni voce migliorata si guadagna 1 punto ogni 1% di riduzione,
  fino a 100 punti per voce (CO2, energia, rifiuti).
- I punti si accumulano sul profilo utente (`puntiEcologici`).
- Dal catalogo premi (`GET /api/premi`) si riscatta un premio con
  `POST /api/premi/{id}/riscatta`: i punti vengono scalati, la
  disponibilità diminuisce e il riscatto resta registrato in attesa
  di consegna. I propri riscatti si vedono con `GET /api/premi/miei-riscatti`.
- Saldo, storico movimenti e classifica: `GET /api/punti/saldo`,
  `GET /api/punti/storico` (guadagni dai rilevamenti e riscatti) e
  `GET /api/punti/classifica` (primi 10 utenti per punti).
- La pagina `http://localhost:8080/premi.html` mostra saldo, catalogo
  con riscatto, propri riscatti, storico e classifica. Per riscattare
  serve il login (`POST /api/auth/login`) con un utente registrato.

## Tecnologie

- Java 17
- Spring Boot 3.4.1 (Web, Security, Data JPA, Thymeleaf, Validation)
- JWT per l'autenticazione
- SQL Server
- Springdoc OpenAPI / Swagger UI
- Maven

## Requisiti

- JDK 17 o superiore
- SQL Server in esecuzione, con un database chiamato `EcoCompanionDB`

## Configurazione

Le credenziali non sono nel codice: vanno passate come variabili d'ambiente.

| Variabile | Descrizione | Default |
| --- | --- | --- |
| `DB_URL` | URL JDBC del database | `jdbc:sqlserver://localhost:1433;databaseName=EcoCompanionDB;trustServerCertificate=true` |
| `DB_USERNAME` | Utente del database | `EcoUser` |
| `DB_PASSWORD` | Password del database | — |
| `SPRING_SECURITY_USER_PASSWORD` | Password dell'utente Spring Security `admin` | — |
| `JWT_SECRET` | Chiave Base64 (almeno 256 bit) per firmare i token JWT | — |

Esempio (PowerShell):

```powershell
$env:DB_PASSWORD = "la-tua-password"
$env:SPRING_SECURITY_USER_PASSWORD = "la-tua-password"
$env:JWT_SECRET = "chiave-base64-di-almeno-256-bit"
```

Esempio (bash):

```bash
export DB_PASSWORD="la-tua-password"
export SPRING_SECURITY_USER_PASSWORD="la-tua-password"
export JWT_SECRET="chiave-base64-di-almeno-256-bit"
```

## Avvio

```bash
./mvnw spring-boot:run
```

Su Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

L'applicazione parte su `http://localhost:8080`. La documentazione API Swagger UI è disponibile su `http://localhost:8080/swagger-ui.html`.

## Test

```bash
./mvnw test
```

## Struttura

- `controller/` — endpoint REST e pagine (auth, registrazione, utenti, inquinamento)
- `service/` — logica applicativa
- `repository/` — accesso ai dati (Spring Data JPA)
- `entity/`, `model/`, `DTO/` — entità e oggetti di trasferimento
- `security/` — configurazione Spring Security e gestione JWT
- `src/main/resources/static/` — pagine HTML, CSS e JavaScript
