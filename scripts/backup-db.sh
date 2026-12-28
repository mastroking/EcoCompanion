#!/usr/bin/env bash
# Backup del database SQL Server (voce 75).
#
# Uso:
#   DB_PASSWORD=... ./scripts/backup-db.sh [cartella-destinazione]
#
# Variabili: DB_HOST (default localhost), DB_PORT (1433), DB_NAME
# (EcoCompanionDB), DB_USERNAME (sa), DB_PASSWORD (obbligatoria).
# Richiede sqlcmd nel PATH oppure il container db di docker-compose
# (in quel caso usa: docker compose exec db ... , vedi docs/DEPLOY.md).
# Il backup viene scritto sul server SQL: per il compose locale la
# cartella /var/opt/mssql/backup e' nel volume sqldata.
set -euo pipefail

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-1433}"
DB_NAME="${DB_NAME:-EcoCompanionDB}"
DB_USERNAME="${DB_USERNAME:-sa}"
CARTELLA="${1:-./backups}"
: "${DB_PASSWORD:?Imposta DB_PASSWORD (mai scriverla in questo file)}"

command -v sqlcmd >/dev/null 2>&1 || {
    echo "sqlcmd non trovato nel PATH." >&2
    echo "Con docker compose: docker compose exec db /opt/mssql-tools18/bin/sqlcmd ..." >&2
    echo "vedi docs/DEPLOY.md, sezione Backup." >&2
    exit 1
}

mkdir -p "$CARTELLA"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
FILE_BACKUP="${DB_NAME}-${TIMESTAMP}.bak"

echo "Backup di $DB_NAME da $DB_HOST:$DB_PORT -> $FILE_BACKUP"
sqlcmd -S "$DB_HOST,$DB_PORT" -U "$DB_USERNAME" -P "$DB_PASSWORD" -C -b \
    -Q "BACKUP DATABASE [$DB_NAME] TO DISK = N'$FILE_BACKUP' WITH INIT, COMPRESSION, STATS = 10;"

echo "Backup completato sul server SQL: $FILE_BACKUP"
echo "Conserva una copia fuori dal server (altro disco/object storage) e"
echo "prova periodicamente il restore con scripts/restore-db.sh."
