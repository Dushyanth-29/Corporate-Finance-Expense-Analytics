# Corporate Finance – Expense Management Microservices

Spring Boot 4.1.1 · Spring Cloud 2025.1.3 · Java 17+

| Module | Port | Role |
|---|---|---|
| `eureka-server` | 8761 | Service discovery |
| `auth-service` | 8081 | Register / login, issues **JWT** (HS256) |
| `expense-service` | 8082, 8083 | **CRUD** for expenses, validates JWT, runs as **2 instances** |
| `api-gateway` | 8080 | Single entry point, **load balances** (`lb://expense-service`, round-robin) |

## Rubric mapping
1. **Microservice implementation** – 4 independent Spring Boot services registered in Eureka, layered (controller / service / repository / dto), validation and global exception handling, actuator health.
2. **JWT authentication** – `auth-service` hashes passwords with BCrypt and issues signed, expiring JWTs. `expense-service` is a stateless OAuth2 resource server that verifies signature + expiry; role claim → `ROLE_USER` / `ROLE_ADMIN`. Missing/invalid token → **401**, `USER` calling an admin-only endpoint → **403**.
3. **CRUD with load balancing** – full Create/Read/Update/Delete (+ status approval, filters). Two `expense-service` instances share one database; the gateway round-robins between them. Every response carries `X-Served-By: expense-service:<port>` so you can see it.

## Run (easiest)
Requires JDK 17+ (no Maven install needed – wrapper included).

```bash
./start-all.sh        # Windows: start-all.bat
./test-flow.sh        # demo: 401, login, CRUD, 403, load balancing
./stop-all.sh
```
Startup takes ~1.5 minutes (services are started in sequence). Check http://localhost:8761 – you should see `AUTH-SERVICE`, `API-GATEWAY` and **two** `EXPENSE-SERVICE` instances.

### Run manually (5 terminals, in this order)
```bash
./mvnw -pl eureka-server spring-boot:run
./mvnw -pl auth-service spring-boot:run
./mvnw -pl expense-service spring-boot:run -Dspring-boot.run.arguments=--server.port=8082
./mvnw -pl expense-service spring-boot:run -Dspring-boot.run.arguments=--server.port=8083
./mvnw -pl api-gateway spring-boot:run
```

## Demo accounts
| user | password | role |
|---|---|---|
| admin | admin123 | ADMIN (can also DELETE and approve/reject) |
| user | user123 | USER (create / read / update) |

## API (all through the gateway, http://localhost:8080)
| Method | Path | Auth |
|---|---|---|
| POST | `/auth/register` `{username,password}` | public |
| POST | `/auth/login` `{username,password}` | public → returns `accessToken` |
| POST | `/api/expenses` | any logged-in user |
| GET | `/api/expenses?category=&status=` | any logged-in user |
| GET | `/api/expenses/{id}` | any logged-in user |
| PUT | `/api/expenses/{id}` | any logged-in user |
| PATCH | `/api/expenses/{id}/status` `{"status":"APPROVED"}` | ADMIN |
| DELETE | `/api/expenses/{id}` | ADMIN |
| GET | `/api/expenses/instance-info` | any logged-in user |

```bash
TOKEN=$(curl -s -X POST localhost:8080/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')

curl -i -X POST localhost:8080/api/expenses -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Taxi","amount":32.75,"category":"TRAVEL","expenseDate":"2026-10-20"}'
```

## Configuration
* **Database** – default is file-based H2 in `~/corporate-finance/` (`AUTO_SERVER=TRUE`, so both expense instances share it; zero setup). For PostgreSQL: `docker compose up -d`, then add `--spring.profiles.active=postgres` to the services.
* **JWT secret** – `JWT_SECRET` env var (≥ 32 chars). It must be identical for `auth-service` and `expense-service`.
* **Ports** – `--server.port=NNNN` on any service; add more `expense-service` instances on new ports and the gateway picks them up automatically.
