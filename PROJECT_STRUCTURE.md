# Project Structure - Goated Airlines v2.0

## Folder structure

```
Goated-Airlines-v2/
├── pom.xml
├── .env.example
├── .gitignore
├── README.md
├── API_DOCUMENTATION.md
├── PROJECT_STRUCTURE.md          (this file)
├── PROJECT_HANDOVER_CHAT1.md
└── src/
    ├── main/
    │   ├── java/com/goatedairlines/v2/
    │   │   ├── GoatedAirlinesV2Application.java
    │   │   ├── config/            # SecurityConfig, OpenApiConfig
    │   │   ├── controller/        # @RestController classes - thin, no business logic
    │   │   ├── dto/
    │   │   │   ├── request/       # Java records, Bean Validation annotations
    │   │   │   └── response/      # Java records
    │   │   ├── entity/            # JPA entities (was "model" in v1.0)
    │   │   ├── enums/             # ported 1:1 from v1.0
    │   │   ├── exception/         # custom exceptions + GlobalExceptionHandler
    │   │   ├── mapper/            # Entity <-> DTO conversion
    │   │   ├── repository/        # Spring Data JPA interfaces
    │   │   ├── security/          # JWT filter/service, UserDetails, CORS/JWT properties
    │   │   ├── service/           # interfaces
    │   │   │   └── impl/          # implementations - the ported business logic lives here
    │   │   ├── util/              # PnrGenerator, FareCalculator, etc.
    │   │   └── validator/         # PaymentDetailValidator
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/      # Flyway: V1 schema, V2 reference data, V3 admin seed
    └── test/
        ├── java/com/goatedairlines/v2/
        │   ├── util/               # pure unit tests
        │   ├── validator/          # pure unit tests
        │   └── integration/        # @SpringBootTest + H2
        └── resources/application-test.yml
```

## Layering rules

```
Controller → DTO → Mapper → Service → Repository → Database
```

- **Controllers** extract the authenticated principal and validated
  request DTO, call exactly one service method, and wrap the result in a
  `ResponseEntity`. No conditionals beyond picking an HTTP status; no SQL,
  no entity manipulation.
- **DTOs** are Java records. Request DTOs carry Bean Validation
  annotations; response DTOs are plain data carriers.
- **Mappers** convert Entities to response DTOs. They're injected into
  and called by **Services**, not Controllers - see "Where mapping
  happens," below.
- **Services** hold every business rule (ownership checks, seat
  hold/release, PNR/ticket generation, payment format validation, status
  transitions). They depend on Repositories directly (not only on their
  "own" repository - e.g. `BookingServiceImpl` also uses `SeatRepository`
  and `FlightRepository`, which is normal in this layering) and on
  Mappers.
- **Repositories** are Spring Data JPA interfaces. Custom queries are
  declared with `@Query`; CRUD is inherited from `JpaRepository`.
- **Entities** are JPA-mapped classes with real `@ManyToOne`/`@OneToOne`
  relationships (v1.0 stored raw foreign-key integers).
- **No entity is ever returned from a Controller.** Every controller
  method returns a DTO.

### Where mapping happens

The spec's layering diagram places Mapper between DTO and Service. In
this codebase, Services depend on Mappers and return response DTOs
directly, rather than Controllers calling Mappers themselves. This is
because several responses here are assembled from *multiple* entities
(`BookingResponse` nests `FlightResponse` + `PassengerResponse`;
`TicketResponse` nests both plus a fare that can come from either a
`Payment` row or a computed fallback). That assembly is business logic,
and pushing it into Controllers to satisfy a stricter reading of the
diagram would either duplicate it across every controller that needs it
or violate "no business logic in Controllers" the other direction.
Mappers are shared, stateless, single-entity-focused components used by
whichever layer needs them.

## Ownership & authorization model

v1.0 was single-user per process, so "can this user see this booking?"
was never a question its code had to ask. A REST API exposes bookings,
payments, and tickets by ID/PNR to any authenticated caller, so every
read/write on those resources checks that `booking.user.userId` equals
the requesting user's ID (extracted from the JWT), *except* the
`/api/admin/**` routes, which are gated by `@PreAuthorize("hasRole('ADMIN')")`
instead. A mismatch returns `404`, not `403` - this avoids confirming to
an unauthorized caller that a booking with that ID/PNR exists at all.

## Authentication flow

1. `POST /api/auth/register` or `/login` -> `AuthenticationServiceImpl`
   -> on success, `JwtService.generateToken` signs a JWT (HS256) with
   claims `sub` (email), `userId`, `role`, `fullName`, `iss`, `iat`, `exp`.
2. The client sends that token as `Authorization: Bearer <token>` on
   every subsequent request.
3. `JwtAuthenticationFilter` (a `OncePerRequestFilter`, registered before
   `UsernamePasswordAuthenticationFilter`) reads the header, validates
   the token via `JwtService`, loads the user via
   `CustomUserDetailsService`, and populates the `SecurityContext` with
   an `AppUserPrincipal` (a `UserDetails` wrapper around the `User`
   entity carrying a `ROLE_<role>` authority).
4. `SecurityConfig` permits `/api/auth/**` and Swagger/health paths;
   everything else requires an authenticated principal, and
   `/api/admin/**` additionally requires `ROLE_ADMIN`.
5. Controllers pull the current user via
   `@AuthenticationPrincipal AppUserPrincipal principal`.
6. Password hashing is BCrypt via Spring Security's
   `BCryptPasswordEncoder` - the same algorithm v1.0's `PasswordUtil`
   used directly.

## Database

Flyway migrations under `src/main/resources/db/migration`:

| Migration | Contents |
|---|---|
| `V1__init_schema.sql` | All 8 tables, exactly as designed in v1.0 (same names/columns/keys), with two adjustments - see below. |
| `V2__seed_reference_data.sql` | The 5 airports, 10 flights, and 1800 seats from the v1.0 database dump (the real user row and real DB password from that dump were deliberately **not** carried over - see `PROJECT_HANDOVER_CHAT1.md`). |
| `V3__seed_admin_user.sql` | One synthetic demo `ADMIN` account. |

**Two deliberate schema adjustments**, both explained in full in
`PROJECT_HANDOVER_CHAT1.md`:
1. v1.0's native MySQL `ENUM` columns became `VARCHAR` + `CHECK`
   constraints (avoids Hibernate schema-validation friction with native
   ENUM columns, and native MySQL `ENUM` isn't supported by H2, which the
   test suite uses).
2. `ON UPDATE CURRENT_TIMESTAMP` was dropped from `updated_at` columns;
   Hibernate's `@UpdateTimestamp` now owns that job so it works
   identically on every database, not just MySQL.

Entity relationships (all FKs from v1.0 are preserved; v2.0 adds proper
JPA associations instead of v1.0's raw integer foreign keys):

```
Airport ←──────┐
               │ (departure/arrival, 2x)
User ──┐    Flight ──── Seat
       │       │           │
       └── Booking ────────┘ (via BookingPassenger)
               │
          BookingPassenger
               │
        ┌──────┴──────┐
     Payment        Ticket
   (1:1, unique)   (1:1, unique)
```

## What v1.0 code maps to what in v2.0

| v1.0 | v2.0 |
|---|---|
| `model/*.java` (raw JDBC beans) | `entity/*.java` (JPA entities with real associations) |
| `repository/interfaces` + `repository/impl` (hand-written JDBC) | `repository/*Repository.java` (Spring Data JPA) |
| `mapper/*` (ResultSet -> model) | `mapper/*` (Entity -> response DTO) |
| `service/interfaces` + `service/impl` | `service/*Service.java` + `service/impl/*ServiceImpl.java` (same business rules) |
| `util/PasswordUtil` | Spring Security `BCryptPasswordEncoder` |
| `util/PnrGenerator` | `util/PnrGenerator` (ported, `SecureRandom` instead of `Random`) |
| `util/SeatSeeder` | `service/SeatGenerationService` (same seat plan) |
| `app/AuthenticationConsole` | `controller/AuthController` + `security/*` (JWT) |
| `app/FlightSearchConsole` | `controller/FlightController`, `SeatController` |
| `app/PassengerConsole` + `SeatSelectionConsole` | `POST /api/bookings` (`BookingController` + `BookingServiceImpl`) |
| `app/PaymentConsole` | `controller/PaymentController` + `PaymentServiceImpl` + `validator/PaymentDetailValidator` |
| `app/TicketGenerator` | `controller/TicketController` + `TicketServiceImpl` |
| `app/UserDashboard` | no longer needed - the frontend owns navigation |
| `config/DatabaseConnection` | Spring Boot `DataSource` auto-configuration + Flyway |
| *(none - v1.0 had no REST layer)* | `controller/*`, `dto/*`, `exception/GlobalExceptionHandler`, `config/OpenApiConfig` |
| *(none - v1.0 had no roles in practice)* | `controller/AdminController` |
