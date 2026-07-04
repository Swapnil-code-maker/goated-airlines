# Goated Airlines v2.0

A Spring Boot REST API re-platforming of **Goated Airlines v1.0** (a Java
console application). v2.0 preserves v1.0's proven booking, payment, and
ticketing business rules behind a modern, layered, JWT-secured REST API,
ready to power a web/React frontend.

Version 1.0 (the console app + its MySQL schema) was **not modified** -
it is treated as a completed, stable reference implementation. See
[`PROJECT_HANDOVER_CHAT1.md`](./PROJECT_HANDOVER_CHAT1.md) for a full
account of what was ported as-is, what was deliberately improved, and why.

---

## Tech stack

| Layer          | Technology                                              |
|----------------|----------------------------------------------------------|
| Language       | Java 21                                                   |
| Framework      | Spring Boot 3.5.16 (final release of the 3.x line - see note below) |
| Build          | Maven                                                     |
| Database       | MySQL 8                                                   |
| Persistence    | Spring Data JPA / Hibernate                               |
| Migrations     | Flyway                                                    |
| Security       | Spring Security 6, JWT (JJWT), BCrypt                     |
| Docs           | springdoc-openapi / Swagger UI                            |
| Validation     | Jakarta Bean Validation                                   |
| Boilerplate    | Lombok                                                     |
| Tests          | JUnit 5, AssertJ, H2 (in-memory), Spring Boot Test         |

> **Spring Boot version note:** the Spring Boot 3.x line reached
> open-source end-of-life on 2026-06-30. Spring Boot 4.x (Spring Framework
> 7) is now current. This project was specified to target "Spring Boot
> 3.x," so it pins **3.5.16** - the last and most-patched 3.x release -
> rather than jumping to 4.x unprompted. If you're starting fresh and
> aren't tied to 3.x, consider migrating to 4.x for continued security
> patches; the migration guide is on spring.io.

---

## Prerequisites

- **JDK 21** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **MySQL 8** running locally or reachable over the network

---

## Setup

### 1. Create the database

```sql
CREATE DATABASE goated_airlines_v2 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'goated_app'@'%' IDENTIFIED BY 'choose-a-real-password';
GRANT ALL PRIVILEGES ON goated_airlines_v2.* TO 'goated_app'@'%';
FLUSH PRIVILEGES;
```

### 2. Configure environment variables

Copy `.env.example` to `.env` (or export the variables directly) and fill
in real values - **never commit real secrets**:

```bash
cp .env.example .env
```

| Variable                | Purpose                                   | Dev default (insecure - override in real use) |
|--------------------------|--------------------------------------------|--------------------------------------------------|
| `DB_URL`                | JDBC URL                                   | `jdbc:mysql://localhost:3306/goated_airlines_v2...` |
| `DB_USERNAME`           | DB user                                    | `goated_app`                                     |
| `DB_PASSWORD`           | DB password                                | `changeme`                                       |
| `JWT_SECRET`            | HMAC signing key (>= 256 bits)             | `dev-only-insecure-secret-key-...`               |
| `JWT_EXPIRATION_MS`     | Token lifetime in ms                       | `86400000` (24h)                                 |
| `SERVER_PORT`           | HTTP port                                  | `8080`                                           |
| `CORS_ALLOWED_ORIGINS`  | Comma-separated allowed frontend origins   | `http://localhost:3000,http://localhost:5173`    |

### 3. Build and run

```bash
mvn clean install
mvn spring-boot:run
```

Flyway runs automatically on startup and creates the schema + seed data
(5 airports, 10 flights, 1800 seats, 1 demo admin account - see
**Security Notes** below).

### 4. Verify it's up

- Health check: `GET http://localhost:8080/actuator/health` -> `{"status":"UP"}`
- Swagger UI: `http://localhost:8080/swagger.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### 5. Run the tests

```bash
mvn test
```

Tests run against an in-memory H2 database (see
`src/test/resources/application-test.yml`) so they need no external MySQL
instance.

---

## Quick smoke test (curl)

```bash
# 1. Register
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane@example.com","password":"Password123","phoneNumber":"9876543210"}'

# 2. Log in (or reuse the token from step 1)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"Password123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")

# 3. Search flights
curl -s "http://localhost:8080/api/flights/search?from=DEL&to=BOM&date=2026-08-15" \
  -H "Authorization: Bearer $TOKEN"

# 4. List seats for flight 1
curl -s http://localhost:8080/api/seats/1 -H "Authorization: Bearer $TOKEN"

# 5. Create a booking (pick an AVAILABLE seatId from step 4)
curl -s -X POST http://localhost:8080/api/bookings \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"flightId":1,"seatId":1,"passengerName":"Jane Doe","age":30,"gender":"FEMALE","passengerType":"ADULT"}'

# 6. Pay (use the bookingId from step 5)
curl -s -X POST http://localhost:8080/api/payments \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"bookingId":1,"paymentMethod":"UPI","upiId":"jane@upi"}'

# 7. Fetch the ticket (use the pnr returned above)
curl -s http://localhost:8080/api/tickets/<PNR> -H "Authorization: Bearer $TOKEN"
```

Full endpoint reference: [`API_DOCUMENTATION.md`](./API_DOCUMENTATION.md).
Codebase layout and architecture rationale: [`PROJECT_STRUCTURE.md`](./PROJECT_STRUCTURE.md).

---

## Security notes

- **Demo admin account:** `admin@goatedairlines.local` / `ChangeMe123!`,
  seeded by `V3__seed_admin_user.sql` purely so the ADMIN-only endpoints
  are usable out of the box. **Change its password or delete it before
  any real deployment.**
- **JWT secret / DB password:** the values in `application.yml` are
  explicit, obviously-fake development defaults. Always override
  `JWT_SECRET` and `DB_PASSWORD` via environment variables outside local
  dev.
- **PII:** the original v1.0 database dump contained one real user
  account (name, email, phone, password hash) and a real local MySQL
  password. Neither was carried into this project - see
  `PROJECT_HANDOVER_CHAT1.md` for details.

---

## Project structure

See [`PROJECT_STRUCTURE.md`](./PROJECT_STRUCTURE.md) for the full package
layout and layering rules.

## API reference

See [`API_DOCUMENTATION.md`](./API_DOCUMENTATION.md) for every endpoint,
or browse Swagger UI at `/swagger.html` once the app is running.

## What changed vs. v1.0, and what's next

See [`PROJECT_HANDOVER_CHAT1.md`](./PROJECT_HANDOVER_CHAT1.md).
