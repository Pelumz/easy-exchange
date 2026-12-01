# EasyExchange

Standalone rebuild of the QuickEx middleware idea as a **new product**:

- **Backend:** Spring Boot API with its own EXNG ledger, cards, collect, backing, partner checks
- **Frontend:** EasyExchange staff console (not QuickEx admin / not the card portal)
- **Target host:** your Heroku apps (API + web). Render blueprint also included (same pattern as Alfa Bank when Heroku free is unavailable).

Alfa Bank / Mifos is out of scope for this build.

## Local run

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./scripts/run-api.sh
# other terminal
./scripts/run-web.sh
./scripts/e2e.sh
```

- Web: http://127.0.0.1:5174
- API: http://127.0.0.1:8088
- Staff: `owner@` / `ops@` / `support@easyexchange.demo`
- Password: `EasyPass123!`
- Login OTP: `246810`
- Collect OTP: `123456`

## Demo path (Wed 11:00 — focus)

1. Sign in as Owner + OTP  
2. Overview: backing OK, partner checks  
3. Customer Ada → fund EXNG → request card → reveal once  
4. Collect: create → OTP `123456` → confirm → settlement PAID  
5. Cards: Auth ₦500 spend (debits EXNG + 1.5%)  
6. Partners: Run partner tests  

## Heroku

```bash
brew install heroku/brew/heroku
heroku login
# commit first, then:
./scripts/deploy-heroku.sh
```

Guide: `~/Desktop/EasyExchange-Heroku-Setup-20261201.md`

## Render fallback

See `render.yaml` + Neon Postgres (same approach Alfa Bank used when Heroku had no free tier).
