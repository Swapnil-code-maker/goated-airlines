package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Airport;

import java.util.List;

public interface AirportService {

    List<Airport> getAllAirports();

    Airport getAirportById(Integer airportId);

}