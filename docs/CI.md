# Integrazione continua (CI)

Voce 72: build + test a ogni push con GitHub Actions. Il workflow è
**già pronto** in `.github/workflows/build.yml` (checkout, Temurin 17,
cache Maven, `./mvnw -B verify`), ma **non è ancora pubblicato**: l'app
GitHub collegata non ha il permesso di scrivere nella cartella
`.github/workflows/`, quindi il file esiste solo in locale.

## Cosa deve fare Ambra per attivarla (una volta sola)

Scegli una delle due strade:

**A. Aggiungere il file a mano su GitHub**

1. Apri il repository su GitHub → **Add file → Create new file**.
2. Nome del file: `.github/workflows/build.yml`.
3. Incolla il contenuto del file locale `.github/workflows/build.yml`.
4. Committa su `main`. Da quel momento ogni push/PR lancia build e test.

**B. Dare il permesso `workflow` al token/app**

1. Se usi un personal access token: GitHub → Settings → Developer
   settings → token → abilita lo scope **`workflow`**, poi fai push del
   file normalmente.
2. Se è un'app GitHub collegata (come Muse): va ri-autorizzata con il
   permesso *Workflows: read and write* sul repository.

Finché la CI non è attiva, la verifica resta `./mvnw verify` in locale e
i badge nel README sono statici (dichiarano "CI da attivare"): appena il
workflow gira, sostituiscili con i badge reali, ad esempio:

```markdown
![Build](https://github.com/<utente>/<repo>/actions/workflows/build.yml/badge.svg)
```

Per il badge coverage serve pubblicare il report JaCoCo (voce 65) da CI,
ad esempio con Codecov o come artifact: da decidere quando la CI parte.

## Cosa gira in CI

- `./mvnw -B verify`: compilazione, test unitari e di integrazione su H2,
  soglia coverage JaCoCo.
- I test Testcontainers SQL Server richiedono Docker: sui runner GitHub
  Docker è disponibile, quindi girano anche quelli (in locale senza
  Docker si saltano da soli).
- Le variabili d'ambiente nel workflow sono valori di test finti
  (`DB_PASSWORD`, `SPRING_SECURITY_USER_PASSWORD`, `JWT_SECRET`):
  i test usano H2, non servono segreti veri. Non mettere mai segreti di
  produzione nel workflow: per il deploy usa i *secrets* del repository.

## Dependabot

`.github/dependabot.yml` è già presente (Maven + GitHub Actions, cadenza
settimanale): funziona appena è sul branch di default, senza bisogno del
permesso `workflow`.

## Scansione vulnerabilità (voce 79)

Da aggiungere al workflow quando la CI è attiva: OWASP dependency-check
come step separato (o plugin Maven con soglia CVSS), così le dipendenze
vulnerabili bloccano la build invece di passare inosservate.
