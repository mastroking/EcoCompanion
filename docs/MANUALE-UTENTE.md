# Manuale utente — EcoCompanion

*Versione 0.1.0 — dicembre 2026. Nello spirito di **document-skills**
(voce 97): questo file è la sorgente del PDF. Per generarlo:*

```bash
pandoc docs/MANUALE-UTENTE.md -o docs/manuale-utente.pdf \
  --pdf-engine=xelatex -V lang=it -V geometry:margin=2.5cm
```

*Senza pandoc/LaTeX, apri `docs/manuale-utente.html` nel browser e usa
"Stampa → Salva come PDF". Gli screenshot vanno inseriti da
`docs/screenshots/` quando catturati.*

---

## Che cos'è EcoCompanion

EcoCompanion ti premia quando riduci il tuo impatto ambientale. Registri
periodicamente tre valori — emissioni di CO2, consumo di energia e
rifiuti prodotti — e ogni volta che un valore migliora rispetto alla
volta precedente guadagni **punti ecologici**. I punti si scambiano con
**premi reali** dal catalogo, oppure si donano a cause ambientali.

## Registrazione e accesso

1. Apri la pagina di registrazione e compila nome, cognome, data di
   nascita, codice fiscale, email, username e password (almeno 8
   caratteri).
2. Se è attiva la verifica email, conferma dall'indirizzo che hai
   indicato.
3. Accedi con username e password. La sessione resta attiva grazie al
   refresh token; con **Logout** la chiudi subito e in modo sicuro.
4. Password dimenticata? Usa "Recupero password" dalla pagina di login:
   ricevi un link a scadenza per impostarne una nuova.

## Registrare un rilevamento

Dalla pagina dei rilevamenti inserisci:

- **CO2** (kg) del periodo;
- **energia** consumata (kWh);
- **rifiuti** prodotti (kg).

Il primo rilevamento fa da base e non assegna punti. Dai successivi:
**1 punto ogni 1% di riduzione** su ciascuna voce, fino a 100 punti per
voce. Esempio: CO2 da 100 a 90 kg (−10%) ed energia da 100 a 80 kWh
(−20%) = **30 punti**.

Regole da sapere:

- C'è un **tetto giornaliero** ai punti, per evitare abusi.
- Registrare rilevamenti in **giorni consecutivi** dà un bonus (streak).
- Con i punti totali sali di **livello**: Bronzo, Argento, Oro.
- I punti **scadono dopo 12 mesi**: ricevi un avviso prima della scadenza.

## Saldo, storico e classifica

- **Saldo**: punti disponibili, livello e streak attuale.
- **Storico**: ogni movimento (guadagni, riscatti, donazioni, scadenze)
  con data e motivo.
- **Classifica**: i migliori utenti del periodo, con la tua posizione
  evidenziata. Il confronto con la media degli altri utenti è anonimo.

## Premi e riscatti

1. Apri il **catalogo premi**: ogni premio mostra categoria, partner,
   costo in punti e disponibilità.
2. Riscatta un premio singolo oppure aggiungi più premi al **carrello** e
   conferma in un'unica operazione.
3. Se il saldo non basta o un premio è esaurito, l'operazione viene
   rifiutata senza scalare punti.
4. A riscatto confermato ricevi un **codice con QR** da presentare al
   partner; lo stato (in attesa, consegnato, scaduto) è visibile in
   **I miei riscatti**.
5. In alternativa, **dona i punti** a una causa ambientale dal catalogo.

## Profilo e preferenze

Nella pagina profilo trovi saldo, livello, storico, riscatti e le
impostazioni dell'account. Puoi scegliere tema chiaro/scuro e lingua
(italiano/inglese) dove disponibili.

## Problemi frequenti

| Problema | Cosa fare |
| --- | --- |
| "Punti insufficienti" | Controlla saldo e costo del premio; registra nuovi rilevamenti per guadagnare punti |
| "Premio non disponibile" | Lo stock è esaurito: riprova più tardi o scegli un altro premio |
| Sessione scaduta | Accedi di nuovo; se succede spesso, segnalalo come bug |
| Non ricevo l'email di verifica/recupero | Controlla spam e indirizzo inserito, poi riprova |

## Privacy in breve

I tuoi rilevamenti servono a calcolare punti e statistiche personali.
Nella classifica compaiono solo username e punti; i confronti con gli
altri utenti sono aggregati e anonimi.
