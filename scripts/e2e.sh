#!/usr/bin/env bash
set -euo pipefail
API_URL="${EASY_API_URL:-http://127.0.0.1:8088}"

echo "== health"
curl -fsS "$API_URL/api/v1/health" | tee /tmp/ee-health.json
echo

echo "== login"
curl -fsS -X POST "$API_URL/api/v1/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"email":"owner@easyexchange.demo","password":"EasyPass123!"}' >/tmp/ee-login.json

echo "== otp"
TOKEN=$(curl -fsS -X POST "$API_URL/api/v1/auth/verify-otp" \
  -H 'Content-Type: application/json' \
  -d '{"email":"owner@easyexchange.demo","otp":"246810"}' | python3 -c 'import sys,json; print(json.load(sys.stdin)["accessToken"])')

echo "== dashboard"
curl -fsS "$API_URL/api/v1/dashboard" -H "Authorization: Bearer $TOKEN" | python3 -m json.tool | head -40

ADA=$(curl -fsS "$API_URL/api/v1/customers" -H "Authorization: Bearer $TOKEN" \
  | python3 -c 'import sys,json; print(next(c["id"] for c in json.load(sys.stdin) if c["qxUid"]=="ee-demo-ada"))')

echo "== collect create for customer $ADA"
REF=$(curl -fsS -X POST "$API_URL/api/v1/collect/payments" \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d "{\"customerId\":$ADA,\"amountMinor\":150000,\"merchantName\":\"E2E Shop\"}" \
  | python3 -c 'import sys,json; print(json.load(sys.stdin)["paymentRef"])')

curl -fsS -X POST "$API_URL/api/v1/collect/payments/$REF/verify-otp" \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"otp":"123456"}' >/dev/null

curl -fsS -X POST "$API_URL/api/v1/collect/payments/$REF/confirm" \
  -H "Authorization: Bearer $TOKEN" | python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["status"]=="SUCCEEDED"; print("collect OK", d["paymentRef"], d["settlementStatus"])'

echo
echo "E2E passed against $API_URL"
