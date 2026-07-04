package com.goatedairlines.service.impl;

import com.goatedairlines.model.Flight;
import com.goatedairlines.repository.interfaces.FlightRepository;
import com.goatedairlines.service.interfaces.FlightService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    @Override
    public Optional<Flight> getFlightById(Integer flightId) {
        return flightRepository.findById(flightId);
    }

    @Override
    public List<Flight> searchFlights(
            Integer departureAirportId,
            Integer arrivalAirportId,
            LocalDate departureDate
    ) {

        return flightRepository.searchFlights(
                departureAirportId,
                arrivalAirportId,
                departureDate
        );

    }

}