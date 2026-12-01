#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

API_APP="${API_APP:-easy-exchange-api}"
WEB_APP="${WEB_APP:-easy-exchange-web}"
REGION="${REGION:-eu}"

command -v heroku >/dev/null || { echo "Install Heroku CLI: brew install heroku/brew/heroku"; exit 1; }
heroku auth:whoami >/dev/null || { echo "Run: heroku login"; exit 1; }
git diff --quiet && git diff --cached --quiet || { echo "Commit your changes first"; exit 1; }

if ! heroku apps:info -a "$API_APP" >/dev/null 2>&1; then
  heroku create "$API_APP" --region "$REGION" --buildpack heroku/java
  heroku addons:create heroku-postgresql:essential-0 -a "$API_APP" --wait
  heroku config:set -a "$API_APP" \
    SPRING_PROFILES_ACTIVE=heroku \
    EASY_JWT_SECRET="$(openssl rand -hex 32)" \
    EASY_DEMO_OTP=246810 \
    EASY_COLLECT_OTP=123456 \
    EASY_SEED_DEMO_DATA=true
fi
if ! heroku apps:info -a "$WEB_APP" >/dev/null 2>&1; then
  heroku create "$WEB_APP" --region "$REGION" --buildpack heroku/nodejs
fi

API_URL=$(heroku apps:info -a "$API_APP" --json | python3 -c 'import sys,json; print(json.load(sys.stdin)["app"]["web_url"].rstrip("/"))')
WEB_URL=$(heroku apps:info -a "$WEB_APP" --json | python3 -c 'import sys,json; print(json.load(sys.stdin)["app"]["web_url"].rstrip("/"))')
heroku config:set -a "$API_APP" EASY_CORS_ORIGINS="$WEB_URL" >/dev/null
heroku config:set -a "$WEB_APP" VITE_API_BASE="$API_URL" >/dev/null

echo "== Deploying API to $API_URL"
git push "https://git.heroku.com/$API_APP.git" "$(git subtree split --prefix api HEAD):refs/heads/main" --force
echo "== Deploying web to $WEB_URL"
git push "https://git.heroku.com/$WEB_APP.git" "$(git subtree split --prefix web HEAD):refs/heads/main" --force

echo "== Waiting for API health"
for i in $(seq 1 60); do
  curl -fsS "$API_URL/api/v1/health" >/dev/null 2>&1 && break
  sleep 5
done
EASY_API_URL="$API_URL" ./scripts/e2e.sh
echo
echo "LIVE:"
echo "  Web: $WEB_URL"
echo "  API: $API_URL"
