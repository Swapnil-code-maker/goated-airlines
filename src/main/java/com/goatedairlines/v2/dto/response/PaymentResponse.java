package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.PaymentMethod;
import com.goatedairlines.v2.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response for {@code POST /api/payments}. When {@code paymentStatus} is
 * {@code SUCCESS}, {@code ticket} is populated in the same response so the
 * frontend can go straight to the ticket/boarding-pass screen without a
 * second call - collapsing v1.0's separate "payment succeeded" print and
 * "ticket generated" print (which always happened back-to-back in
 * {@code FlightSearchConsole.completeBooking}) into one API response.
 */
public record PaymentResponse(

        Long paymentId,
        Long bookingId,
        String pnr,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        String transactionReference,
        LocalDateTime paymentTime,
        TicketResponse ticket

) {
}
