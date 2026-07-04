# API Documentation - Goated Airlines v2.0

Base URL (local): `http://localhost:8080`
Interactive docs: `http://localhost:8080/swagger.html` (OpenAPI JSON at `/v3/api-docs`)

## Authentication

All endpoints except `POST /api/auth/register`, `POST /api/auth/login`,
and the Swagger/health endpoints require a JWT sent as:

```
Authorization: Bearer <token>
```

Obtain a token from `/api/auth/register` or `/api/auth/login`. Tokens
expire after `JWT_EXPIRATION_MS` (default 24h) - there is no refresh
endpoint in v2.0 (v1.0 had no session expiry concept at all, since it was
a single in-memory console session); log in again to get a new token.

Every error response has this shape:

```json
{
  "timestamp": "2026-07-02T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Booking not found.",
  "path": "/api/bookings/999",
  "validationErrors": null
}
```

`validationErrors` is populated only for 400 responses caused by Bean
Validation failures, e.g.:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "validationErrors": [
    { "field": "email", "message": "Email must be a valid email address" }
  ]
}
```

---

## Auth

### `POST /api/auth/register`
**Public.** Creates a `USER`-role account and returns a JWT.

Request:
```json
{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "password": "Password123",
  "phoneNumber": "9876543210"
}
```
| Field | Rules |
|---|---|
| fullName | required, 2-100 chars |
| email | required, valid email format, unique |
| password | required, >= 8 chars |
| phoneNumber | required, 10-15 digits |

Response `201 Created`:
```json
{
  "token": "eyJ...",
  "tokenType": "Bearer",
  "userId": 1,
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "role": "USER"
}
```
Errors: `409 Conflict` if the email is already registered.

### `POST /api/auth/login`
**Public.**
Request: `{"email": "...", "password": "..."}`
Response `200 OK`: same shape as register's response.
Errors: `401 Unauthorized` - `"Invalid email or password"` (deliberately
identical message whether the email doesn't exist or the password is
wrong, matching v1.0).

---

## Users

### `GET /api/users/profile`
**Auth required.** Returns the authenticated user's own profile (never
includes the password hash).

Response `200 OK`:
```json
{
  "userId": 1,
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "phoneNumber": "9876543210",
  "role": "USER",
  "status": "ACTIVE",
  "createdAt": "2026-07-01T12:00:00"
}
```

---

## Airports

### `GET /api/airports`
**Auth required.** Lists all airports (for search from/to pickers).

Response `200 OK`:
```json
[
  { "airportId": 1, "airportCode": "DEL", "airportName": "Indira Gandhi International Airport", "city": "Delhi", "state": "Delhi", "country": "India" }
]
```

---

## Flights

### `GET /api/flights`
**Auth required.** All flights, ordered by departure time.

### `GET /api/flights/search?from=DEL&to=BOM&date=2026-08-15`
**Auth required.** Exact match on departure/arrival airport IATA code and
an exact departure **date** (not a range); only `SCHEDULED` flights are
returned. Mirrors v1.0's `FlightSearchConsole` search exactly.

| Param | Type | Notes |
|---|---|---|
| from | string | departure airport IATA code, e.g. `DEL` |
| to | string | arrival airport IATA code, e.g. `BOM` |
| date | string | `yyyy-MM-dd` |

Response `200 OK`:
```json
[
  {
    "flightId": 1,
    "flightNumber": "GA101",
    "departureAirport": { "airportId": 1, "airportCode": "DEL", "airportName": "...", "city": "Delhi", "state": "Delhi", "country": "India" },
    "arrivalAirport": { "airportId": 2, "airportCode": "BOM", "...": "..." },
    "departureTime": "2026-08-15T09:00:00",
    "arrivalTime": "2026-08-15T11:10:00",
    "baseFare": 4999.00,
    "flightStatus": "SCHEDULED",
    "totalSeats": 180
  }
]
```

### `GET /api/flights/{flightId}`
**Auth required.** Single flight by ID. `404` if not found.

---

## Seats

### `GET /api/seats/{flightId}`
**Auth required.** All seats for a flight, each with its computed fare.

Response `200 OK`:
```json
[
  {
    "seatId": 1,
    "flightId": 1,
    "seatNumber": "1A",
    "seatClass": "FIRST_CLASS",
    "seatStatus": "AVAILABLE",
    "priceMultiplier": 2.00,
    "finalFare": 9998.00
  }
]
```
`finalFare = flight.baseFare * seat.priceMultiplier` (v1.0's exact pricing rule).

---

## Bookings

One seat, one passenger per booking (v1.0 never supported multiple
passengers per booking). All booking endpoints enforce **ownership**: you
can only read/cancel your own bookings (404, not 403, on someone else's -
see `PROJECT_STRUCTURE.md` for why).

### `POST /api/bookings`
**Auth required.** Holds the seat and creates a `PENDING_PAYMENT` booking.

Request:
```json
{
  "flightId": 1,
  "seatId": 5,
  "passengerName": "Jane Doe",
  "age": 30,
  "gender": "FEMALE",
  "passengerType": "ADULT"
}
```
| Field | Rules |
|---|---|
| flightId, seatId | required |
| passengerName | required, <= 100 chars |
| age | required, 1-120 |
| gender | required: `MALE` \| `FEMALE` \| `OTHER` |
| passengerType | required: `ADULT` \| `CHILD` \| `INFANT` |

Response `201 Created`:
```json
{
  "bookingId": 1,
  "pnr": "AB12CD34EF",
  "bookingStatus": "PENDING_PAYMENT",
  "bookingDate": "2026-07-02T10:00:00",
  "flight": { "...": "FlightResponse" },
  "passenger": { "passengerName": "Jane Doe", "age": 30, "gender": "FEMALE", "passengerType": "ADULT", "seatNumber": "1A", "seatClass": "FIRST_CLASS" },
  "fareAmount": 9998.00
}
```
Errors: `404` flight/seat not found - `400` seat doesn't belong to that
flight - `409` seat is not `AVAILABLE`.

### `GET /api/bookings/my`
**Auth required.** All of the authenticated user's own bookings.

### `GET /api/bookings/{bookingId}` / `GET /api/bookings/pnr/{pnr}`
**Auth required.** A single booking by ID or PNR (owner only).

### `DELETE /api/bookings/{bookingId}`
**Auth required.** Cancels a booking and releases its seat back to
`AVAILABLE`. Only valid while the booking is `PENDING_PAYMENT`.
Response: `204 No Content`.
Errors: `409` if already `CANCELLED` or already `CONFIRMED` (paid
bookings can't be self-service cancelled - v1.0 never did this either).

---

## Payments

Each call to `POST /api/payments` is **one payment attempt** (see
`PROJECT_STRUCTURE.md` for why v1.0's "3 attempts" loop doesn't carry
over as a server-side counter). Call it again to retry, or
`DELETE /api/bookings/{id}` to give up.

### `POST /api/payments`
**Auth required.**

Request shape depends on `paymentMethod`:

```jsonc
// UPI
{ "bookingId": 1, "paymentMethod": "UPI", "upiId": "jane@upi" }

// CREDIT_CARD / DEBIT_CARD
{ "bookingId": 1, "paymentMethod": "CREDIT_CARD", "cardNumber": "1234567812345678", "cardExpiry": "12/28", "cardCvv": "123" }

// NET_BANKING
{ "bookingId": 1, "paymentMethod": "NET_BANKING", "bankCode": "HDFC" }  // SBI | HDFC | ICICI | AXIS
```

Format rules (ported verbatim from v1.0's `PaymentConsole`):
- UPI: `username@handle` pattern
- Card: 16 digits; expiry `MM/YY`; CVV 3 digits
- Net banking: one of `SBI`, `HDFC`, `ICICI`, `AXIS` (case-insensitive)

Response `200 OK` (success - booking is now `CONFIRMED`, seat `BOOKED`,
ticket issued and returned inline):
```json
{
  "paymentId": 1,
  "bookingId": 1,
  "pnr": "AB12CD34EF",
  "amount": 9998.00,
  "paymentMethod": "UPI",
  "paymentStatus": "SUCCESS",
  "transactionReference": "TXN1A2B3C4D5E6F",
  "paymentTime": "2026-07-02T10:05:00",
  "ticket": {
    "ticketId": 1,
    "ticketNumber": "TKT1A2B3C4D",
    "pnr": "AB12CD34EF",
    "issueDate": "2026-07-02T10:05:00",
    "bookingDate": "2026-07-02T10:00:00",
    "fareAmount": 9998.00,
    "flight": { "...": "FlightResponse" },
    "passenger": { "...": "PassengerResponse" }
  }
}
```
Response `200 OK` (format invalid - booking stays `PENDING_PAYMENT`,
`ticket` is `null`, `paymentStatus` is `FAILED`). Note a transaction
reference is generated even on failure, matching v1.0 exactly.

Errors: `404` booking not found - `409` booking is not `PENDING_PAYMENT`.

### `GET /api/payments/booking/{bookingId}`
**Auth required.** The payment for a booking (owner only). `404` if none exists yet.

---

## Tickets

### `GET /api/tickets/{pnr}`
**Auth required.** The e-ticket / boarding pass for a PNR (owner only).
Same shape as the `ticket` object under Payments above.

---

## Admin (role `ADMIN` required)

A demo admin account is seeded - see README "Security Notes."

### `POST /api/admin/flights`
Creates a flight and generates its 180-seat inventory automatically.

Request:
```json
{
  "flightNumber": "GA111",
  "departureAirportId": 1,
  "arrivalAirportId": 2,
  "departureTime": "2026-09-01T09:00:00",
  "arrivalTime": "2026-09-01T11:10:00",
  "baseFare": 5199.00
}
```
Response `201 Created`: a `FlightResponse`.
Errors: `409` flight number already exists - `400` airports identical or
arrival before departure.

### `GET /api/admin/bookings`
Every booking in the system, regardless of owner.

---

## HTTP status code summary

| Code | Meaning |
|---|---|
| 200 | Success (read, or a payment attempt regardless of SUCCESS/FAILED outcome) |
| 201 | Resource created (register, booking, admin flight creation) |
| 204 | Success, no body (cancel booking) |
| 400 | Malformed request / Bean Validation failure / business-rule violation |
| 401 | Missing/invalid/expired JWT, or bad login credentials |
| 403 | Authenticated but lacking the required role (e.g. non-admin hitting `/api/admin/**`) |
| 404 | Resource not found, **or** it exists but you don't own it |
| 409 | Conflict with current state (duplicate email, seat unavailable, booking already paid, etc.) |
| 500 | Unexpected server error |
