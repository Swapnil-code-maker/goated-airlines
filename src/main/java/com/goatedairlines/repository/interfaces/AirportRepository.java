package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Airport;

import java.util.List;
import java.util.Optional;

public interface AirportRepository {

    Airport save(Airport airport);

    Optional<Airport> findById(Integer airportId);

    List<Airport> findAll();

    Airport update(Airport airport);

    boolean delete(Integer airportId);

}