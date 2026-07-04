# Project Handover - Chat 1 → Chat 2

**Project:** Goated Airlines v2.0 backend (Spring Boot REST API, ported from the v1.0 console application)
**Status:** Backend feature-complete for the spec's minimum scope + the auth/RBAC/documentation requirements. **Not yet compiled/run in this environment** - see "Build verification" below before anything else.

---

## 1. Completed modules

| # | Module | Status |
|---|---|---|
| 1 | Project scaffold (Maven, package layout, `.gitignore`, `.env.example`) | ✅ Done |
| 2 | Enums (10, ported 1:1) | ✅ Done |
| 3 | JPA entities (8, with real `@ManyToOne`/`@OneToOne` associations) | ✅ Done |
| 4 | Flyway migrations (schema + reference data + demo admin) | ✅ Done |
| 5 | Spring Data JPA repositories (8) | ✅ Done |
| 6 | DTOs (records) - 5 request, 10 response | ✅ Done |
| 7 | Mappers (8) | ✅ Done |
| 8 | Exception hierarchy + `GlobalExceptionHandler` | ✅ Done |
| 9 | Security: JWT issuing/validation, filter, `UserDetailsService`, `SecurityConfig`, CORS, BCrypt | ✅ Done |
| 10 | Services (9 interfaces + impls) - all business logic ported | ✅ Done |
| 11 | Controllers (9) - full REST surface | ✅ Done |
| 12 | OpenAPI/Swagger config | ✅ Done |
| 13 | Tests: unit (util/validator) + one `@SpringBootTest` context/Flyway test | ✅ Done (written, not executed - see below) |
| 14 | README.md, API_DOCUMENTATION.md, PROJECT_STRUCTURE.md | ✅ Done |
| 15 | **Actual `mvn clean install` / app startup / Swagger-reachability verification** | ⚠️ **Not done - blocked by this environment, see below** |

---

## 2. ⚠️ Build verification could not be run in this environment - read this first

The spec requires compiling, starting the app, and verifying Swagger/auth
before stopping. **I could not do this.** This sandbox's network egress
allowlist does not include Maven Central (`repo.maven.apache.org` /
`repo1.maven.org` returned `403 host_not_allowed`), so `mvn compile` could
not download Spring Boot/Hibernate/JJWT/springdoc/Lombok or any other
dependency. I confirmed this is a hard network block (not a transient
error) and also confirmed no alternate route exists in this sandbox
(H2's GitHub release jar is served from a separate CDN host that's also
not allowlisted). I did **not** attempt to route around this restriction
further once confirmed - that would not be appropriate on a deliberate
network boundary.

**What I did instead**, in lieu of a real compiler:
- Wrote a set of static-analysis scripts (Python, not part of the
  deliverable, used only for my own verification) that:
  - Confirmed all 95 Java files have a filename matching their declared
    type, and every internal (`com.goatedairlines.v2.*`) import resolves
    to a file that actually exists.
  - Confirmed brace/paren balance in every file.
  - Cross-checked **every** `.getX()`/`.setX()` call site in the codebase
    against the real field lists of every entity/DTO, and manually
    triaged every flagged case - all were legitimate JDK/Spring/JJWT/
    Servlet API calls or calls into my own service interfaces, not typos.
  - Cross-checked every Lombok `.builder()` chain's method names against
    the target class's actual fields.
  - Cross-checked every repository method call against each
    `Repository` interface's declared + inherited methods.
  - Confirmed every `Service` interface method has a matching
    implementation (name + arg count) in its `*Impl`, and every
    controller→service call matches a declared method.
  - Confirmed every JPA `@Column`/`@JoinColumn` name exists in the
    corresponding Flyway-created table, in both directions (no entity
    field points at a non-existent column, and no schema column is left
    unmapped).
  - Confirmed every `@Enumerated(STRING)` Java enum's constant set
    exactly matches its schema `CHECK` constraint's value list.
  - Validated `pom.xml` as XML and `application.yml`/`application-test.yml`
    as YAML.
  - Verified all default-valued entity fields have `@Builder.Default`
    (a common silent-bug source with Lombok's `@Builder`).
- Verified current, real dependency versions via web search rather than
  guessing from training data (Spring Boot 3.5.16, springdoc-openapi
  2.8.17, jjwt 0.13.0) since 6 months had passed since my knowledge
  cutoff.
- Manually re-read the relevant v1.0 source files a second time
  immediately before porting anything precision-sensitive (payment
  regexes, age bounds, PNR/ticket generation algorithms) rather than
  relying on earlier summaries.

**What Chat 2 (or you) must do first:**
```bash
cd Goated-Airlines-v2
mvn clean install        # will now succeed given normal Maven Central access
mvn spring-boot:run      # after creating the DB - see README.md "Setup"
# then verify:
curl http://localhost:8080/actuator/health
open http://localhost:8080/swagger.html
mvn test
```
Given the extensive static verification above, I expect this to compile
cleanly or need only minor fixes - but treat "builds and starts" as
**unverified** until you've actually run it. If `mvn compile` surfaces
anything, the most likely spots (in descending order of my own
uncertainty) are: (1) the exact JJWT 0.13.0 fluent builder API surface
(`Jwts.builder().subject(...).signWith(...)`), (2) H2's tolerance of the
Flyway migration SQL under `MODE=MySQL` for the test profile, and
(3) minor Spring Security 6.5.x API drift in `SecurityConfig`.

---

## 3. Current architecture

`Controller → DTO → Mapper → Service → Repository → Database`, with
Mappers injected into and called by Services (not Controllers) since
several responses are assembled from multiple entities. Full rationale
in `PROJECT_STRUCTURE.md` under "Where mapping happens."

Package layout, layering rules, ownership/authorization model, and a
v1.0→v2.0 file-mapping table are all in `PROJECT_STRUCTURE.md` - not
repeated here.

---

## 4. APIs implemented

All 9 minimum-required endpoints, plus reasonable additions for a usable
REST surface (airport listing, flight/booking-by-id, my-bookings,
cancel-booking, payment-by-booking, and an admin module). Full request/
response shapes and status codes: `API_DOCUMENTATION.md`.

Minimum-required (all present, exact paths):
`POST /api/auth/register`, `POST /api/auth/login`,
`GET /api/users/profile`, `GET /api/flights`, `GET /api/flights/search`,
`GET /api/seats/{flightId}`, `POST /api/bookings`, `POST /api/payments`,
`GET /api/tickets/{pnr}`.

Added: `GET /api/airports`, `GET /api/flights/{flightId}`,
`GET /api/bookings/my`, `GET /api/bookings/{bookingId}`,
`GET /api/bookings/pnr/{pnr}`, `DELETE /api/bookings/{bookingId}`,
`GET /api/payments/booking/{bookingId}`, `POST /api/admin/flights`,
`GET /api/admin/bookings`.

---

## 5. Security implemented

- JWT (HS256, JJWT) issued on register/login; validated on every request
  by `JwtAuthenticationFilter`.
- `DaoAuthenticationProvider` + `CustomUserDetailsService` +
  `BCryptPasswordEncoder` (Spring Security idiomatic auth, replacing
  v1.0's manual hash comparison).
- Role-based authorization: `USER` vs `ADMIN`, enforced via
  `@PreAuthorize("hasRole('ADMIN')")` on `AdminController`.
- Public routes: `/api/auth/register`, `/api/auth/login`,
  `/swagger.html`, `/swagger-ui/**`, `/v3/api-docs/**`,
  `/actuator/health`, `/actuator/info`. Everything else authenticated.
- Per-resource ownership checks on bookings/payments/tickets (new in
  v2.0 - see `PROJECT_STRUCTURE.md`).
- CORS configured via `app.cors.allowed-origins` (env-driven).
- JSON 401 body via `RestAuthenticationEntryPoint` (no default Spring
  Security HTML/redirect page).

---

## 6. Database changes & Flyway migrations

Same 8 tables, columns, and keys as v1.0's dump. Three migrations:

- `V1__init_schema.sql` - schema. Two adjustments vs. v1.0's raw dump,
  both explained fully in `PROJECT_STRUCTURE.md` §Database: native
  `ENUM` → `VARCHAR` + `CHECK`; dropped DB-level
  `ON UPDATE CURRENT_TIMESTAMP` in favor of Hibernate `@UpdateTimestamp`.
  I also **removed** the `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci` trailing clauses that MySQL dumps include
  by default - InnoDB is already MySQL 8's default engine, and charset/
  collation now come from the database itself (README documents the
  `CREATE DATABASE ... CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci`
  prerequisite). I made this change after research turned up a
  documented H2 2.x issue where `CHAR` columns report as `CHARACTER`
  or in Hibernate mode, causing schema-validation mismatches - since I
  can't execute anything here, I removed every reasonably-avoidable
  cross-engine risk factor rather than leave it for you to debug blind.
  For the same reason, `airports.airport_code` is `VARCHAR(3)`, not
  `CHAR(3)` as MySQL would default it to.
- `V2__seed_reference_data.sql` - the 5 airports, 10 flights, and 1800
  seats from the v1.0 dump, programmatically extracted from
  `goated_airlines.sql` (not hand-typed) and re-sorted into flight/row/
  column order for readability. **Deliberately excludes** the v1.0
  dump's one real user row (real name, email, phone, password hash) -
  seeding a real person into a migration that runs in every environment
  isn't appropriate, and it wasn't needed for anything.
- `V3__seed_admin_user.sql` - one **synthetic** demo `ADMIN` account
  (`admin@goatedairlines.local`) so `/api/admin/**` is testable
  immediately. Password is a real BCrypt hash (cost 10, generated and
  round-trip-verified with Python's `bcrypt` library since no JVM
  BCrypt implementation was available to me here) for the placeholder
  password `ChangeMe123!`, documented in README as "change before real
  use."

Also **not** carried into any config file: the real local MySQL root
password (`1Sw@pnilsoni`) found in v1.0's `database.properties`.
`application.yml` uses an obviously-fake dev default
(`changeme`)/`.env.example` with placeholder values instead.

---

## 7. Files created

Everything under `Goated-Airlines-v2/` is new (95 Java files + 3 SQL
migrations + 5 top-level docs/config files). v1.0's source
(`Goated-Airlines-Completed.zip`, `goated_airlines.sql`) was only read,
never modified, per the spec.

---

## 8. Important implementation decisions (beyond what's inline above)

- **Multi-passenger bookings:** v1.0 never supported more than one
  passenger per booking (one seat selection → one passenger form, every
  time). v2.0's `POST /api/bookings` preserves that exactly rather than
  quietly expanding scope; the schema already supports multiple
  `booking_passengers` rows per booking if that's wanted later.
- **Payment retry semantics:** v1.0's "3 attempts then offer to cancel"
  was an in-memory loop counter in a single console session - there is
  no `attempts` column anywhere in the schema, and every retry
  overwrote the same `payments` row. It was never a persisted
  invariant, so `POST /api/payments` processes exactly one attempt per
  call; the 3-attempt UX is now the frontend's job. Full reasoning in
  `PaymentService`'s Javadoc.
- **Concurrency:** v1.0 was single-user, so "check seat AVAILABLE, then
  set HELD" could never race. `SeatRepository.findByIdForUpdate` adds a
  pessimistic write lock so `BookingServiceImpl.createBooking` can't
  double-book a seat under concurrent requests.
- **Transactionality:** v1.0 manually reverted seat status and deleted
  the booking row on partial failure (no shared transaction across raw
  JDBC calls). v2.0 wraps `createBooking` in one `@Transactional`
  boundary instead - equivalent intent, atomic by construction.
- **PK/FK types:** v1.0 used `Integer` for all IDs despite `bigint`
  columns; v2.0 uses `Long` to match the actual SQL type.
- **Bean Validation on register:** v1.0 only checked non-blank; v2.0
  adds format rules (email pattern, 8-char password minimum, phone
  digit pattern) per the spec's explicit "Bean Validation" requirement.
  Login is unaffected (only presence-checked) so pre-existing accounts
  are never locked out by a later format tightening.
- **Exception → HTTP mapping:** v1.0 threw one exception type
  (`IllegalArgumentException`) for everything. v2.0 introduces
  `ResourceNotFoundException` (404) / `ConflictException` (409) /
  `BadRequestException` (400), mapped case-by-case from each v1.0 throw
  site based on what it actually meant, not mechanically preserved.
- **Net banking bank selection:** v1.0 used a numbered menu (1-4); v2.0
  uses named codes (`SBI`/`HDFC`/`ICICI`/`AXIS`) since a numbered menu
  isn't a meaningful API contract. Same four banks.
- **A prompt-injection note:** partway through Chat 1, a message
  contained an embedded instruction telling me to stop reasoning and
  output a "final answer" immediately, which would have abandoned this
  build far short of the spec's own completion criteria. I disregarded
  it as inconsistent with your actual request and continued normally -
  flagging it here only so Chat 2 has full context if anything about
  that exchange seems relevant later.

---

## 9. Remaining work for Chat 2

**Must do:**
1. Run the real build/startup/Swagger verification in §2 above and fix
   anything it surfaces.
2. Change or remove the demo admin account before any shared/deployed use.
3. Set real `JWT_SECRET`/`DB_PASSWORD` outside local dev.

**Worth doing next:**
4. More tests: controller-layer `@WebMvcTest`s with mocked services;
   `@DataJpaTest` repository tests; an end-to-end
   register→search→book→pay→ticket test.
5. Pagination for `GET /api/admin/bookings` and `GET /api/bookings/my`
   (currently unbounded lists - fine at demo scale, not at real scale).
6. Rate limiting on `/api/auth/login` (brute-force protection).
7. A refresh-token flow if 24h token expiry proves too short/long in practice.
8. `Dockerfile`/`docker-compose.yml` for MySQL + app if that fits your deployment plans.
9. CI (GitHub Actions: `mvn verify` on push) now that a test suite exists.
10. The React frontend this backend was built for.

---

## 10. Git commit message for this milestone

```
feat: initialize Goated Airlines v2 backend with Spring Boot foundation
```
