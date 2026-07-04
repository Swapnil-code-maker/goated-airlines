package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response for {@code POST /api/bookings}, {@code GET /api/bookings/{id}},
 * and {@code GET /api/bookings/my}.
 */
public record BookingResponse(

        Long bookingId,
        String pnr,
        BookingStatus bookingStatus,
        LocalDateTime bookingDate,
        FlightResponse flight,
        PassengerResponse passenger,
        BigDecimal fareAmount

) {
}
