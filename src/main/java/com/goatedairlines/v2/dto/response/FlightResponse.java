package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.FlightStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response representing a flight, with nested airport details so clients
 * don't need a second round trip to render a search result row.
 */
public record FlightResponse(

        Long flightId,
        String flightNumber,
        AirportResponse departureAirport,
        AirportResponse arrivalAirport,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        BigDecimal baseFare,
        FlightStatus flightStatus,
        Integer totalSeats

) {
}
