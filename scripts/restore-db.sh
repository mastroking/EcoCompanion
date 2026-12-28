#!/usr/bin/env bash
# Restore di un backup SQL Server creato da scripts/backup-db.sh (voce 75).
#
# Uso:
#   DB_PASSWORD=... ./scripts/restore-db.sh <file.bak> [--conferma]
#
# ATTENZIONE: sovrascrive il database DB_NAME (default EcoCompanionDB).
# Senza --conferma chiede conferma interattiva. Ferma l'app prima del
# restore (docker compose stop app) e riavviala dopo.
set -euo pipefail

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-1433}"
DB_NAME="${DB_NAME:-EcoCompanionDB}"
DB_USERNAME="${DB_USERNAME:-sa}"
: "${DB_PASSWORD:?Imposta DB_PASSWORD (mai scriverla in questo file)}"

FILE_BACKUP="${1:?Uso: restore-db.sh <file.bak> [--conferma]}"
CONFERMA="${2:-}"

command -v sqlcmd >/dev/null 2>&1 || {
    echo "sqlcmd non trovato nel PATH (vedi docs/DEPLOY.md, sezione Backup)." >&2
    exit 1
}

if [ "$CONFERMA" != "--conferma" ]; then
    printf 'Sovrascrivo il database %s su %s con %s. Continuare? [s/N] ' \
        "$DB_NAME" "$DB_HOST" "$FILE_BACKUP"
    read -r risposta
    case "$risposta" in
        s|S|si|SI) ;;
        *) echo "Restore annullato."; exit 1 ;;
    esac
fi

echo "Restore di $DB_NAME da $FILE_BACKUP"
sqlcmd -S "$DB_HOST,$DB_PORT" -U "$DB_USERNAME" -P "$DB_PASSWORD" -C -b -Q "
ALTER DATABASE [$DB_NAME] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
RESTORE DATABASE [$DB_NAME] FROM DISK = N'$FILE_BACKUP' WITH REPLACE, STATS = 10;
ALTER DATABASE [$DB_NAME] SET MULTI_USER;"

echo "Restore completato. Riavvia l'app e lancia scripts/smoke-test.sh."
