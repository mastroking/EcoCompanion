#!/usr/bin/env bash
# Release versionata (voce 77): aggiorna CHANGELOG, crea commit e tag.
#
# Uso:
#   ./scripts/release.sh 0.2.0
#
# Cosa fa:
#   1. verifica working tree pulita e versione in formato X.Y.Z;
#   2. sposta la sezione "Unreleased" del CHANGELOG sotto la nuova
#      versione con la data di oggi;
#   3. crea il commit "Release vX.Y.Z" e il tag annotato vX.Y.Z.
# NON fa push: lo fai tu dopo aver controllato (git push && git push --tags).
set -euo pipefail

VERSIONE="${1:?Uso: release.sh X.Y.Z}"
if ! printf '%s' "$VERSIONE" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+$'; then
    echo "Versione non valida: $VERSIONE (atteso X.Y.Z)" >&2
    exit 1
fi

cd "$(git rev-parse --show-toplevel)"

if [ -n "$(git status --porcelain)" ]; then
    echo "Working tree non pulita: committa o stash prima della release." >&2
    git status --short >&2
    exit 1
fi

if git rev-parse "v$VERSIONE" >/dev/null 2>&1; then
    echo "Il tag v$VERSIONE esiste gia'." >&2
    exit 1
fi

DATA="$(date +%Y-%m-%d)"
# Inserisce l'intestazione della nuova versione subito dopo "## [Unreleased]".
python3 - "$VERSIONE" "$DATA" <<'PYEOF'
import pathlib, sys
versione, data = sys.argv[1], sys.argv[2]
percorso = pathlib.Path("CHANGELOG.md")
testo = percorso.read_text(encoding="utf-8")
marcatore = "## [Unreleased]"
if marcatore not in testo:
    sys.exit("CHANGELOG.md: sezione [Unreleased] non trovata")
testo = testo.replace(
    marcatore,
    f"{marcatore}\n\n## [{versione}] - {data}",
    1,
)
percorso.write_text(testo, encoding="utf-8")
PYEOF

git add CHANGELOG.md
git commit -m "Release v$VERSIONE"
git tag -a "v$VERSIONE" -m "EcoCompanion v$VERSIONE"

echo "Release v$VERSIONE pronta (commit + tag locali)."
echo "Per pubblicare: git push && git push --tags"
echo "Ricorda di allineare <version> nel pom.xml se vuoi che il jar la riporti."
