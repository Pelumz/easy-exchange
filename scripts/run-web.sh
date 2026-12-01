#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../web"
if [[ ! -d node_modules ]]; then
  npm install
fi
export VITE_API_BASE="${VITE_API_BASE:-http://127.0.0.1:8088}"
exec npm run dev
