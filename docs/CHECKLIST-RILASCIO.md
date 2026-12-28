# Checklist di rilascio

Ripetibile per ogni versione (voce 96). Copia la lista nella issue/PR di
release e spunta man mano.

## Prima del rilascio

- [ ] Tutte le PR della versione sono mergiate su `main`
- [ ] `./mvnw verify` verde in locale (e in CI, quando attiva)
- [ ] Test Testcontainers eseguiti almeno una volta con Docker disponibile
- [ ] `CHANGELOG.md`: sezione [Unreleased] completa e leggibile
- [ ] README/docs allineati (API, variabili d'ambiente, pagine)
- [ ] Nessun segreto nel repository (`git grep` su password/chiavi note)
- [ ] Migrazioni Flyway provate su una copia del DB di produzione
- [ ] Versione decisa secondo SemVer (major/minor/patch)

## Rilascio

- [ ] `./scripts/release.sh X.Y.Z` (changelog, commit, tag `vX.Y.Z`)
- [ ] `git push && git push --tags`
- [ ] Release GitHub creata dal tag con le note dal changelog

## Deploy

- [ ] Backup del DB di produzione (`scripts/backup-db.sh`) e copia fuori dal server
- [ ] Deploy prima su **staging**, smoke test: `./scripts/smoke-test.sh <url-staging>`
- [ ] Variabili d'ambiente di produzione verificate (tabella nel README)
- [ ] Deploy in produzione (immagine Docker o jar, profilo `prod`)
- [ ] Smoke test in produzione: `./scripts/smoke-test.sh <url-prod>`
      con `ECO_USERNAME`/`ECO_PASSWORD` di un utente di controllo
- [ ] `/actuator/health` risponde `UP`, log senza errori nuovi

## Dopo il rilascio

- [ ] Verifica manuale dei flussi chiave: registrazione, login, rilevamento, riscatto
- [ ] Monitoraggio prime ore: errori, tempi di risposta, spazio disco del DB
- [ ] Issue di release chiusa; eventuali problemi noti annotati nel changelog
- [ ] Piano di rollback pronto: tag precedente + restore da backup
      (`scripts/restore-db.sh`) se serve
