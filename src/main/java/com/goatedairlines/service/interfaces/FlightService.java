package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Flight;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightService {

    /**
     * Returns all flights.
     *
     * @return List of all flights
     */
    List<Flight> getAllFlights();

    /**
     * Returns flight by ID.
     *
     * @param flightId Flight ID
     * @return Flight if found
     */
    Optional<Flight> getFlightById(Integer flightId);

    /**
     * Searches flights based on departure airport,
     * arrival airport and departure date.
     *
     * @param departureAirportId Departure Airport ID
     * @param arrivalAirportId Arrival Airport ID
     * @param departureDate Departure Date
     * @return List of matching flights
     */
    List<Flight> searchFlights(
            Integer departureAirportId,
            Integer arrivalAirportId,
            LocalDate departureDate
    );

}