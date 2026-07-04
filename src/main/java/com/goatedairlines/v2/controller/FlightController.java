package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.response.FlightResponse;
import com.goatedairlines.v2.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Port of v1.0's {@code FlightSearchConsole} listing/search screens.
 */
@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Tag(name = "Flights")
@SecurityRequirement(name = "bearerAuth")
public class FlightController {

    private final FlightService flightService;

    @GetMapping
    @Operation(summary = "List all flights", description = "Unfiltered flight listing, ordered by departure time.")
    public ResponseEntity<List<FlightResponse>> getAllFlights() {
        return ResponseEntity.ok(flightService.getAllFlights());
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search flights",
            description = "Exact match on departure/arrival airport IATA code and departure date (SCHEDULED flights only) - "
                    + "same semantics as v1.0's FlightSearchConsole search."
    )
    public ResponseEntity<List<FlightResponse>> searchFlights(
            @Parameter(description = "Departure airport IATA code, e.g. DEL", example = "DEL")
            @RequestParam String from,
            @Parameter(description = "Arrival airport IATA code, e.g. BOM", example = "BOM")
            @RequestParam String to,
            @Parameter(description = "Departure date (ISO yyyy-MM-dd)", example = "2026-08-15")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(flightService.searchFlights(from, to, date));
    }

    @GetMapping("/{flightId}")
    @Operation(summary = "Get a single flight by ID")
    public ResponseEntity<FlightResponse> getFlightById(@PathVariable Long flightId) {
        return ResponseEntity.ok(flightService.getFlightById(flightId));
    }

}
