-- ============================================================================
-- V1__init_schema.sql
--
-- Initial schema for Goated Airlines v2.0.
--
-- This reproduces the Version 1.0 database design (see the project's
-- PROJECT_HANDOVER_CHAT1.md for the two deliberate adjustments made here:
-- native MySQL ENUM columns became VARCHAR + CHECK constraints, and
-- `ON UPDATE CURRENT_TIMESTAMP` was dropped in favor of Hibernate-managed
-- `updated_at` columns). Every table name, column name, data type width,
-- primary key, foreign key, and unique constraint from v1.0 is preserved.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- airports
-- ----------------------------------------------------------------------------
CREATE TABLE airports (
    airport_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    airport_code VARCHAR(3)  NOT NULL,
    airport_name VARCHAR(100) NOT NULL,
    city         VARCHAR(50)  NOT NULL,
    state        VARCHAR(50)  NOT NULL,
    country      VARCHAR(50)  NOT NULL,
    CONSTRAINT uk_airports_code UNIQUE (airport_code)
);

-- ----------------------------------------------------------------------------
-- users
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    user_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL,
    password     VARCHAR(255) NOT NULL,
    phone_number VARCHAR(15)  NOT NULL,
    role         VARCHAR(20)  NOT NULL DEFAULT 'USER',
    status       VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at   TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

-- ----------------------------------------------------------------------------
-- flights
-- ----------------------------------------------------------------------------
CREATE TABLE flights (
    flight_id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_number         VARCHAR(10) NOT NULL,
    departure_airport_id  BIGINT      NOT NULL,
    arrival_airport_id    BIGINT      NOT NULL,
    departure_time        DATETIME    NOT NULL,
    arrival_time          DATETIME    NOT NULL,
    base_fare             DECIMAL(10, 2) NOT NULL,
    flight_status         VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    total_seats           INT         NOT NULL,
    created_at            TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_flights_number UNIQUE (flight_number),
    CONSTRAINT fk_flight_departure_airport FOREIGN KEY (departure_airport_id) REFERENCES airports (airport_id),
    CONSTRAINT fk_flight_arrival_airport FOREIGN KEY (arrival_airport_id) REFERENCES airports (airport_id),
    CONSTRAINT chk_flights_status CHECK (flight_status IN ('SCHEDULED', 'BOARDING', 'DELAYED', 'CANCELLED', 'COMPLETED'))
);

CREATE INDEX idx_flights_departure_airport ON flights (departure_airport_id);
CREATE INDEX idx_flights_arrival_airport ON flights (arrival_airport_id);

-- ----------------------------------------------------------------------------
-- seats
-- ----------------------------------------------------------------------------
CREATE TABLE seats (
    seat_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    flight_id        BIGINT      NOT NULL,
    seat_number      VARCHAR(5)  NOT NULL,
    seat_class       VARCHAR(20) NOT NULL,
    seat_status      VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    price_multiplier DECIMAL(3, 2) NOT NULL,
    CONSTRAINT uk_flight_seat UNIQUE (flight_id, seat_number),
    CONSTRAINT fk_seat_flight FOREIGN KEY (flight_id) REFERENCES flights (flight_id) ON DELETE CASCADE,
    CONSTRAINT chk_seats_class CHECK (seat_class IN ('ECONOMY', 'PREMIUM_ECONOMY', 'BUSINESS', 'FIRST_CLASS')),
    CONSTRAINT chk_seats_status CHECK (seat_status IN ('AVAILABLE', 'HELD', 'BOOKED'))
);

-- ----------------------------------------------------------------------------
-- bookings
-- ----------------------------------------------------------------------------
CREATE TABLE bookings (
    booking_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    pnr               VARCHAR(10) NOT NULL,
    user_id           BIGINT      NOT NULL,
    flight_id         BIGINT      NOT NULL,
    booking_status    VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    booking_date      TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    waitlist_position INT NULL,
    CONSTRAINT uk_bookings_pnr UNIQUE (pnr),
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT fk_booking_flight FOREIGN KEY (flight_id) REFERENCES flights (flight_id),
    CONSTRAINT chk_bookings_status CHECK (booking_status IN ('PENDING_PAYMENT', 'CONFIRMED', 'WAITLISTED', 'CANCELLED'))
);

CREATE INDEX idx_bookings_user ON bookings (user_id);
CREATE INDEX idx_bookings_flight ON bookings (flight_id);

-- ----------------------------------------------------------------------------
-- booking_passengers
-- ----------------------------------------------------------------------------
CREATE TABLE booking_passengers (
    booking_passenger_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id           BIGINT      NOT NULL,
    seat_id              BIGINT      NOT NULL,
    passenger_name        VARCHAR(100) NOT NULL,
    age                   INT         NOT NULL,
    gender                VARCHAR(10) NOT NULL,
    passenger_type        VARCHAR(10) NOT NULL DEFAULT 'ADULT',
    CONSTRAINT uk_booking_seat UNIQUE (booking_id, seat_id),
    CONSTRAINT fk_bp_booking FOREIGN KEY (booking_id) REFERENCES bookings (booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_bp_seat FOREIGN KEY (seat_id) REFERENCES seats (seat_id),
    CONSTRAINT chk_bp_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_bp_passenger_type CHECK (passenger_type IN ('ADULT', 'CHILD', 'INFANT'))
);

CREATE INDEX idx_bp_seat ON booking_passengers (seat_id);

-- ----------------------------------------------------------------------------
-- payments
-- ----------------------------------------------------------------------------
CREATE TABLE payments (
    payment_id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id             BIGINT      NOT NULL,
    amount                 DECIMAL(10, 2) NOT NULL,
    payment_method         VARCHAR(20) NOT NULL,
    payment_status         VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transaction_reference  VARCHAR(50) NULL,
    payment_time           TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payment_booking UNIQUE (booking_id),
    CONSTRAINT uk_payment_transaction_reference UNIQUE (transaction_reference),
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings (booking_id),
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('UPI', 'CREDIT_CARD', 'DEBIT_CARD', 'NET_BANKING')),
    CONSTRAINT chk_payments_status CHECK (payment_status IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED'))
);

-- ----------------------------------------------------------------------------
-- tickets
-- ----------------------------------------------------------------------------
CREATE TABLE tickets (
    ticket_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id    BIGINT      NOT NULL,
    ticket_number VARCHAR(20) NOT NULL,
    issue_date    TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ticket_booking UNIQUE (booking_id),
    CONSTRAINT uk_ticket_number UNIQUE (ticket_number),
    CONSTRAINT fk_ticket_booking FOREIGN KEY (booking_id) REFERENCES bookings (booking_id)
);
