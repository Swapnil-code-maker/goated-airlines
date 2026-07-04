package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.response.SeatResponse;
import com.goatedairlines.v2.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Port of v1.0's {@code SeatSelectionConsole} listing screen.
 */
@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@Tag(name = "Seats")
@SecurityRequirement(name = "bearerAuth")
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{flightId}")
    @Operation(summary = "List seats for a flight", description = "Includes each seat's computed fare (baseFare x priceMultiplier).")
    public ResponseEntity<List<SeatResponse>> getSeatsByFlight(@PathVariable Long flightId) {
        return ResponseEntity.ok(seatService.getSeatsByFlight(flightId));
    }

}
