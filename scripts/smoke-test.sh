#!/usr/bin/env bash
# Smoke test post-deploy (voce 70): health, catalogo premi, login, saldo.
#
# Uso:
#   ./scripts/smoke-test.sh [BASE_URL]
#   BASE_URL=https://eco.example.it ECO_USERNAME=... ECO_PASSWORD=... ./scripts/smoke-test.sh
#
# Senza ECO_USERNAME/ECO_PASSWORD verifica solo health e catalogo.
# Esce con codice != 0 al primo controllo fallito.
set -euo pipefail

BASE_URL="${1:-${BASE_URL:-http://localhost:8080}}"
BASE_URL="${BASE_URL%/}"

passo() { printf '\n==> %s\n' "$1"; }
fallisci() { printf 'FALLITO: %s\n' "$1" >&2; exit 1; }

# Restituisce il corpo se HTTP 200, altrimenti fallisce.
get_ok() {
    local percorso="$1" token="${2:-}"
    local args=(-sS -w '\n%{http_code}')
    [ -n "$token" ] && args+=(-H "Authorization: Bearer $token")
    local risposta codice corpo
    risposta="$(curl "${args[@]}" "$BASE_URL$percorso")" || fallisci "curl $percorso"
    codice="${risposta##*$'\n'}"
    corpo="${risposta%$'\n'*}"
    [ "$codice" = "200" ] || fallisci "GET $percorso -> HTTP $codice: $corpo"
    printf '%s' "$corpo"
}

passo "Health check: $BASE_URL/actuator/health"
health="$(get_ok /actuator/health)"
case "$health" in
    *'"UP"'*) echo "OK: $health" ;;
    *) fallisci "health non UP: $health" ;;
esac

passo "Catalogo premi"
# /api/v1 preferito, /api come compatibilita'.
if ! premi="$(get_ok /api/v1/premi 2>/dev/null)"; then
    premi="$(get_ok /api/premi)"
fi
echo "OK: catalogo raggiungibile (${#premi} byte)"

if [ -n "${ECO_USERNAME:-}" ] && [ -n "${ECO_PASSWORD:-}" ]; then
    passo "Login come $ECO_USERNAME"
    login_risposta=""
    for percorso in /api/v1/auth/login /api/auth/login; do
        login_risposta="$(curl -sS -w '\n%{http_code}' -X POST "$BASE_URL$percorso" \
            -H 'Content-Type: application/json' \
            -d "{\"username\":\"$ECO_USERNAME\",\"password\":\"$ECO_PASSWORD\"}")"
        [ "${login_risposta##*$'\n'}" = "200" ] && break
        login_risposta=""
    done
    [ -n "$login_risposta" ] || fallisci "login non riuscito"
    corpo="${login_risposta%$'\n'*}"
    token="$(printf '%s' "$corpo" | sed -n 's/.*"accessToken"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')"
    [ -n "$token" ] || fallisci "accessToken assente nella risposta di login: $corpo"
    echo "OK: login riuscito, accessToken ricevuto"

    passo "Saldo punti (endpoint protetto)"
    if ! saldo="$(get_ok /api/v1/punti/saldo "$token" 2>/dev/null)"; then
        saldo="$(get_ok /api/punti/saldo "$token")"
    fi
    echo "OK: $saldo"
else
    echo
    echo "Nota: ECO_USERNAME/ECO_PASSWORD non impostate, salto login e saldo."
fi

echo
echo "Smoke test superato per $BASE_URL"
