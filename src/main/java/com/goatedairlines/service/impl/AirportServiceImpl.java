package com.goatedairlines.service.impl;

import com.goatedairlines.model.Airport;
import com.goatedairlines.repository.interfaces.AirportRepository;
import com.goatedairlines.service.interfaces.AirportService;

import java.util.List;

public class AirportServiceImpl implements AirportService {

    private final AirportRepository airportRepository;

    public AirportServiceImpl(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    @Override
    public List<Airport> getAllAirports() {
        return airportRepository.findAll();
    }

    @Override
    public Airport getAirportById(Integer airportId) {

        if (airportId == null) {
            throw new IllegalArgumentException("Airport ID cannot be null.");
        }

        return airportRepository.findById(airportId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Airport not found with ID: " + airportId
                        ));
    }

}