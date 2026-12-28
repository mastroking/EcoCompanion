# Codice morto e duplicazioni da ripulire

Elenco nello spirito di **Understand-Anything** (voce 94). Strumento:
`./scripts/analizza-codice.sh` (TODO/FIXME, classi mai referenziate,
setter vuoti, SQL duplicati). Ogni voce va verificata prima della
rimozione: qui sono segnate con stato e responsabile suggerito.

## Da rimuovere / correggere

| Voce | Dove | Problema | Stato |
| --- | --- | --- | --- |
| `UserController` vuoto | `controller/UserController.java` | Controller senza endpoint (solo un esempio commentato): o si implementa il profilo utente o si rimuove | segnalato al backend |
| Setter no-op `setAverageCo2` | `entity/PollutionStats.java` | Corpo vuoto: chi lo chiama crede di impostare la media CO2 e non succede nulla. Correggere in `setAverageCO2` o rimuovere | segnalato al backend |
| `register.js` / `main.js` legacy | `static/js/` | Script delle prime pagine: verificare se le pagine nuove li usano ancora; se no, rimuovere insieme ai riferimenti | da verificare col frontend |
| SQL duplicati | `src/main/java/.../Database/CreateTables/`, `src/main/java/.../SQL/` vs `src/main/resources/db/` | Stessi script in due posti (voce 6): tenere solo le migrazioni Flyway / `resources/db` | segnalato al backend |
| Link statici legacy | pagine HTML | Riferimenti tipo `/static/CSS/styles.css` o `/static/templates/login.html`: Spring serve `static/` dalla root, quindi i percorsi corretti sono `/CSS/styles.css`, `/templates/login.html` (il test `FrontendStaticTest` li intercetta) | da verificare col frontend |
| Password hash in `Utente.toString()` | `model/Utente.java` | Il `toString` include `passwordHash`: rischio di finire nei log. Rimuoverlo dal `toString` | segnalato al backend |

## Da valutare

- **`PollutionStats`**: se le statistiche vengono calcolate al volo dai
  rilevamenti, l'entità potrebbe non servire più; se resta, le medie
  fisse divise per 30 vanno riviste.
- **Template sotto `static/templates/`**: le pagine Thymeleaf di solito
  stanno in `resources/templates/`; verificare che la posizione attuale
  sia voluta e coerente con `HomeController`.
- **Commenti didattici lunghi** nelle prime classi: utili all'inizio,
  ora appesantiscono; ridurre dove il codice è chiaro.

## Procedura

1. `./scripts/analizza-codice.sh` per rigenerare i candidati.
2. Per ogni candidato: cerca riferimenti (`grep -Rw NomeClasse src`),
   controlla riflessione/serializzazione/configurazione.
3. Rimuovi in una PR dedicata alla pulizia, con `./mvnw verify` verde.
4. Aggiorna questa tabella (voce chiusa con data e PR).
