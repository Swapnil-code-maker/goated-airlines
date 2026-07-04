package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Flight;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightRepository {

    Flight save(Flight flight);

    Optional<Flight> findById(Integer flightId);

    List<Flight> findAll();

    Flight update(Flight flight);

    boolean delete(Integer flightId);

    List<Flight> searchFlights(
            Integer departureAirportId,
            Integer arrivalAirportId,
            LocalDate departureDate
    );

}