#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

export PATH="/opt/homebrew/bin:$PATH"
command -v render >/dev/null || { echo "Install Render CLI first"; exit 1; }
render whoami -o text >/tmp/ee-render-whoami.txt || {
  echo "Run: render login"
  echo "Then re-run this script."
  exit 1
}
echo "Render user: $(cat /tmp/ee-render-whoami.txt)"

OWNER_JSON=$(curl -fsS -H "Authorization: Bearer $(render config 2>/dev/null | true)" https://api.render.com/v1/owners 2>/dev/null || true)

echo
echo "Open Blueprint deploy (one click):"
echo "  https://dashboard.render.com/select-repo?type=blueprint"
echo "  Repo: Pelumz/easy-exchange  (render.yaml)"
echo
echo "Or after connecting the GitHub repo in Render:"
echo "  New Blueprint → this repo → apply"
echo
echo "Expected URLs:"
echo "  https://easy-exchange-web.onrender.com"
echo "  https://easy-exchange-api.onrender.com/api/v1/health"
