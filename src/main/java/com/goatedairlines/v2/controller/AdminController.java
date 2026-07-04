package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.request.CreateFlightRequest;
import com.goatedairlines.v2.dto.response.BookingResponse;
import com.goatedairlines.v2.dto.response.FlightResponse;
import com.goatedairlines.v2.service.BookingService;
import com.goatedairlines.v2.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ADMIN-only endpoints. New in v2.0: v1.0 defined a {@code UserRole.ADMIN}
 * value but the console never used it for anything, since a single-user
 * terminal app has no notion of "other users' data" to protect. A REST API
 * does, so this controller gives the role introduced by the v2.0 spec's
 * Role-Based Authorization requirement a real capability: creating flights
 * (with seats auto-generated via the {@code SeatGenerationService} port of
 * v1.0's SeatSeeder) and viewing every booking in the system.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Requires role ADMIN.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final FlightService flightService;
    private final BookingService bookingService;

    @PostMapping("/flights")
    @Operation(summary = "Create a flight", description = "Also generates its 180-seat inventory (SeatGenerationService).")
    public ResponseEntity<FlightResponse> createFlight(@Valid @RequestBody CreateFlightRequest request) {
        FlightResponse response = flightService.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/bookings")
    @Operation(summary = "List every booking in the system")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

}
