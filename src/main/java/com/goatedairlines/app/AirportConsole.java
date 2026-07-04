package com.goatedairlines.app;

import com.goatedairlines.model.Airport;
import com.goatedairlines.service.interfaces.AirportService;

import java.util.List;

public class AirportConsole {

    private final AirportService airportService;

    public AirportConsole(AirportService airportService) {
        this.airportService = airportService;
    }

    public void displayAirports() {

        List<Airport> airports = airportService.getAllAirports();

        System.out.println();
        System.out.println("========== AVAILABLE AIRPORTS ==========");

        for (Airport airport : airports) {

            System.out.printf(
                    "%-3d %-5s %-20s %-20s%n",
                    airport.getAirportId(),
                    airport.getAirportCode(),
                    airport.getAirportName(),
                    airport.getCity()
            );

        }

        System.out.println("========================================");
    }

}