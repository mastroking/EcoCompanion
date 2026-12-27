# EcoCompanion

Applicazione web Spring Boot per la registrazione degli utenti e il tracciamento dei dati sull'inquinamento.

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
