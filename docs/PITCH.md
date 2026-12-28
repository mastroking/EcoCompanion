# EcoCompanion — presentazione del progetto

*Nello spirito di **document-skills** (voce 98): sorgente per PDF/slide.
Ogni sezione è una slide. Generazione:*

```bash
# PDF
pandoc docs/PITCH.md -o docs/pitch.pdf --pdf-engine=xelatex -V lang=it
# Slide (Beamer) oppure HTML
pandoc docs/PITCH.md -t beamer -o docs/pitch-slide.pdf
pandoc docs/PITCH.md -t slidy -s -o docs/pitch-slide.html
```

---

## Il problema

Ridurre il proprio impatto ambientale è faticoso e poco gratificante:
i consumi sono numeri astratti, i progressi non si vedono e la
motivazione cala in fretta.

## L'idea

**EcoCompanion trasforma la riduzione dell'inquinamento in punti, e i
punti in premi reali.** Registri CO2, energia e rifiuti; ogni
miglioramento rispetto al rilevamento precedente ti fa guadagnare punti
in proporzione alla riduzione ottenuta.

## Come funziona

1. **Misuri** — inserisci CO2, kWh e rifiuti del periodo.
2. **Guadagni** — 1 punto ogni 1% di riduzione, con streak per i giorni
   consecutivi e livelli Bronzo/Argento/Oro.
3. **Riscatti** — premi reali di partner locali con codice QR, carrello
   multiplo, oppure donazione dei punti a cause ambientali.

## Perché funziona

- Feedback immediato e concreto: il progresso si vede in punti e grafici.
- Gamification sana: obiettivi, badge, classifica, sfide.
- Premi veri, non solo medaglie virtuali: il partner guadagna clienti
  attenti all'ambiente, l'utente guadagna qualcosa di tangibile.

## Il prodotto oggi

- App web Spring Boot (Java 17) con autenticazione JWT sicura
  (refresh token con rotazione, ruoli utente/admin).
- Punti, movimenti auditabili, catalogo premi con stock e partner,
  storico e classifica.
- API versionate documentate (OpenAPI), profili dev/prod/staging,
  Docker, backup e smoke test.

## Roadmap

- Le 100 migliorie in lavorazione: sicurezza completa, frontend
  ridisegnato e accessibile, PWA, gamification e social (badge, team,
  quiz, eventi), deploy in cloud con HTTPS e CI.
- Partner reali sul territorio e premi stagionali.
- Integrazioni: dati meteo/qualità dell'aria, import consumi, notifiche.

## Chiusura

EcoCompanion rende conveniente fare la cosa giusta: **meno inquinamento,
più punti, premi veri.**
