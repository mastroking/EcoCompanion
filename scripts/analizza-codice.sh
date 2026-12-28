#!/usr/bin/env bash
# Analisi leggera del codice (voce 94): TODO/FIXME, classi Java mai
# referenziate fuori dal proprio file, file SQL duplicati, file statici
# legacy. Solo lettura: non modifica nulla. I risultati vanno valutati a
# mano (vedi docs/CODICE-MORTO.md) prima di cancellare qualcosa.
set -euo pipefail

cd "$(git rev-parse --show-toplevel 2>/dev/null || pwd)"

echo "== TODO / FIXME / XXX =="
grep -RnE 'TODO|FIXME|XXX' src/main src/test --include='*.java' --include='*.js' \
    --include='*.html' || echo "(nessuno)"

echo
echo "== Classi Java referenziate solo nel proprio file (candidate codice morto) =="
echo "(escluse: applicazione, controller, config, entita' JPA, test)"
while IFS= read -r file; do
    classe="$(basename "$file" .java)"
    case "$file" in
        *Application.java|*/controller/*|*/config/*|*/entity/*|*/model/*) continue ;;
    esac
    riferimenti="$(grep -Rl --include='*.java' -w "$classe" src/main src/test \
        | grep -v "^$file\$" | wc -l | tr -d ' ')"
    if [ "$riferimenti" = "0" ]; then
        echo "  $file  ($classe)"
    fi
done <<EOF
$(find src/main/java -name '*.java' | sort)
EOF

echo
echo "== Setter con corpo vuoto (possibili no-op) =="
grep -RnE -A1 'public void set[A-Za-z]+\([^)]*\) \{\s*$' src/main/java --include='*.java' \
    | grep -B1 -E '^\S+[-:][0-9]+[-:]\s*\}' || echo "(nessuno rilevato con questa euristica)"

echo
echo "== File SQL fuori da src/main/resources (duplicati da rimuovere) =="
find src/main/java -name '*.sql' || true
find src/main/java -name '*.sql' | grep -q . || echo "(nessuno)"

echo
echo "== Duplicati per nome tra resources/db e altre cartelle =="
find src -name '*.sql' -exec basename {} \; | sort | uniq -d || true

echo
echo "== File statici =="
find src/main/resources/static -type f | sort
