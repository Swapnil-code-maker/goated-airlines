package com.goatedairlines.v2.dto.response;

public record AirportResponse(

        Long airportId,
        String airportCode,
        String airportName,
        String city,
        String state,
        String country

) {
}
