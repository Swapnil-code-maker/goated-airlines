package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.response.AirportResponse;
import com.goatedairlines.v2.service.AirportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * New in v2.0 - v1.0's console read airports internally to populate its
 * search prompts; a REST frontend needs an endpoint to fetch that same
 * list for its own from/to dropdowns.
 */
@RestController
@RequestMapping("/api/airports")
@RequiredArgsConstructor
@Tag(name = "Airports")
@SecurityRequirement(name = "bearerAuth")
public class AirportController {

    private final AirportService airportService;

    @GetMapping
    @Operation(summary = "List all airports")
    public ResponseEntity<List<AirportResponse>> getAllAirports() {
        return ResponseEntity.ok(airportService.getAllAirports());
    }

}
