package com.goatedairlines.v2.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response for {@code GET /api/tickets/{pnr}}. Field set mirrors the
 * boarding-pass summary v1.0's {@code TicketGenerator} printed to the
 * console: PNR, ticket number, passenger + seat, flight + airports, fare
 * paid, booking date, and issue date.
 */
public record TicketResponse(

        Long ticketId,
        String ticketNumber,
        String pnr,
        LocalDateTime issueDate,
        LocalDateTime bookingDate,
        BigDecimal fareAmount,
        FlightResponse flight,
        PassengerResponse passenger

) {
}
