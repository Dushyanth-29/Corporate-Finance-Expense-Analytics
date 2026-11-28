#!/usr/bin/env bash
# End-to-end demo through the gateway (JWT + CRUD + load balancing).
GW=http://localhost:8080
json() { sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p'; }

echo "== 1. Call without token (expect 401)"
curl -s -o /dev/null -w "HTTP %{http_code}\n" $GW/api/expenses

echo "== 2. Login as USER and ADMIN"
USER_TOKEN=$(curl -s -X POST $GW/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"user","password":"user123"}' | json)
ADMIN_TOKEN=$(curl -s -X POST $GW/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | json)
echo "user token:  ${USER_TOKEN:0:30}..."
echo "admin token: ${ADMIN_TOKEN:0:30}..."

echo "== 3. CREATE"
curl -s -X POST $GW/api/expenses -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Client dinner","description":"Q3 review","amount":125.50,"category":"MEALS","expenseDate":"2026-10-01"}'
echo
echo "== 4. READ all"
curl -s $GW/api/expenses -H "Authorization: Bearer $USER_TOKEN"; echo
echo "== 5. UPDATE id=1"
curl -s -X PUT $GW/api/expenses/1 -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Client dinner (updated)","description":"Q3 review","amount":140.00,"category":"MEALS","expenseDate":"2026-10-01"}'
echo
echo "== 6. USER tries DELETE (expect 403)"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X DELETE $GW/api/expenses/1 -H "Authorization: Bearer $USER_TOKEN"
echo "== 7. ADMIN approves, then DELETE (expect 204)"
curl -s -X PATCH $GW/api/expenses/1/status -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' -d '{"status":"APPROVED"}'; echo
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X DELETE $GW/api/expenses/1 -H "Authorization: Bearer $ADMIN_TOKEN"

echo "== 8. LOAD BALANCING - 6 calls, watch X-Served-By alternate"
for i in 1 2 3 4 5 6; do
  curl -s -D - -o /dev/null $GW/api/expenses -H "Authorization: Bearer $USER_TOKEN" | grep -i '^x-served-by'
done
