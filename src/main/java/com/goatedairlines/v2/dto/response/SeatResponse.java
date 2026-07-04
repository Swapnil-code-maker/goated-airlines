package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.SeatClass;
import com.goatedairlines.v2.enums.SeatStatus;

import java.math.BigDecimal;

/**
 * Response representing a seat. {@code finalFare} is computed as
 * {@code flight.baseFare * seat.priceMultiplier}, exactly as v1.0's
 * {@code FlightSearchConsole} computed it, so the frontend never has to
 * duplicate that pricing rule.
 */
public record SeatResponse(

        Long seatId,
        Long flightId,
        String seatNumber,
        SeatClass seatClass,
        SeatStatus seatStatus,
        BigDecimal priceMultiplier,
        BigDecimal finalFare

) {
}
