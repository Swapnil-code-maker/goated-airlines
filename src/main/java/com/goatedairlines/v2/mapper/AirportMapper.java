package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.AirportResponse;
import com.goatedairlines.v2.entity.Airport;
import org.springframework.stereotype.Component;

@Component
public class AirportMapper {

    public AirportResponse toResponse(Airport airport) {
        if (airport == null) {
            return null;
        }
        return new AirportResponse(
                airport.getAirportId(),
                airport.getAirportCode(),
                airport.getAirportName(),
                airport.getCity(),
                airport.getState(),
                airport.getCountry()
        );
    }

}
