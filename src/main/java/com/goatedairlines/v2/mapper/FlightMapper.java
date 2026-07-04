package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.FlightResponse;
import com.goatedairlines.v2.entity.Flight;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FlightMapper {

    private final AirportMapper airportMapper;

    public FlightResponse toResponse(Flight flight) {
        if (flight == null) {
            return null;
        }
        return new FlightResponse(
                flight.getFlightId(),
                flight.getFlightNumber(),
                airportMapper.toResponse(flight.getDepartureAirport()),
                airportMapper.toResponse(flight.getArrivalAirport()),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getBaseFare(),
                flight.getFlightStatus(),
                flight.getTotalSeats()
        );
    }

}
