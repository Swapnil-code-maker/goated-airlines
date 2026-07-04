package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.request.CreateFlightRequest;
import com.goatedairlines.v2.dto.response.FlightResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Port of v1.0's {@code FlightService}. {@link #searchFlights} preserves
 * v1.0's exact search contract: departure airport code, arrival airport
 * code, and an exact departure date, restricted to SCHEDULED flights.
 */
public interface FlightService {

    List<FlightResponse> getAllFlights();

    List<FlightResponse> searchFlights(String fromAirportCode, String toAirportCode, LocalDate departureDate);

    FlightResponse getFlightById(Long flightId);

    /**
     * New in v2.0 (ADMIN only): create a flight and generate its seat
     * inventory in one step via {@link SeatGenerationService}, the port of
     * v1.0's SeatSeeder. v1.0 never exposed flight creation as a user
     * action (flights were seeded directly into the database), so this
     * gives the ADMIN role introduced by the v2.0 spec a real capability.
     */
    FlightResponse createFlight(CreateFlightRequest request);

}
