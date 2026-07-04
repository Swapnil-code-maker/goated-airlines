package com.goatedairlines.v2.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payload for {@code POST /api/admin/flights} (ADMIN only). New in v2.0 -
 * v1.0 never exposed flight creation as an action; flights were inserted
 * directly into the database. {@code totalSeats} is always 180 (fixed by
 * {@link com.goatedairlines.v2.service.SeatGenerationService}'s seat plan,
 * ported from v1.0's SeatSeeder), so it is not a client input.
 */
public record CreateFlightRequest(

        @NotBlank(message = "Flight number is required")
        @Pattern(regexp = "^[A-Z0-9]{2,10}$", message = "Flight number must be 2-10 uppercase letters/digits")
        String flightNumber,

        @NotNull(message = "Departure airport ID is required")
        Long departureAirportId,

        @NotNull(message = "Arrival airport ID is required")
        Long arrivalAirportId,

        @NotNull(message = "Departure time is required")
        @Future(message = "Departure time must be in the future")
        LocalDateTime departureTime,

        @NotNull(message = "Arrival time is required")
        @Future(message = "Arrival time must be in the future")
        LocalDateTime arrivalTime,

        @NotNull(message = "Base fare is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Base fare must be greater than 0")
        BigDecimal baseFare

) {
}
