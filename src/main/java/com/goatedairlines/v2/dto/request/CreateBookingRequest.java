package com.goatedairlines.v2.dto.request;

import com.goatedairlines.v2.enums.Gender;
import com.goatedairlines.v2.enums.PassengerType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for {@code POST /api/bookings}.
 *
 * <p>Mirrors v1.0's {@code SeatSelectionConsole} + {@code PassengerConsole}
 * flow exactly: one seat, one passenger per booking (v1.0 never supported
 * multi-passenger bookings). {@code age} bounds (1-120 inclusive) are
 * ported verbatim from {@code PassengerConsole}'s
 * {@code age <= 0 || age > 120} check.</p>
 */
public record CreateBookingRequest(

        @NotNull(message = "Flight ID is required")
        Long flightId,

        @NotNull(message = "Seat ID is required")
        Long seatId,

        @NotBlank(message = "Passenger name is required")
        @Size(max = 100, message = "Passenger name must not exceed 100 characters")
        String passengerName,

        @NotNull(message = "Age is required")
        @Min(value = 1, message = "Age must be a valid age")
        @Max(value = 120, message = "Age must be a valid age")
        Integer age,

        @NotNull(message = "Gender is required")
        Gender gender,

        @NotNull(message = "Passenger type is required")
        PassengerType passengerType

) {
}
