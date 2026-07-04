package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.request.CreateBookingRequest;
import com.goatedairlines.v2.dto.response.BookingResponse;
import com.goatedairlines.v2.security.AppUserPrincipal;
import com.goatedairlines.v2.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Port of v1.0's {@code SeatSelectionConsole} -&gt; {@code PassengerConsole}
 * -&gt; {@code BookingService.createBooking} flow, plus new read/cancel
 * endpoints a REST frontend needs that the console never did (it only ever
 * showed the booking it had just made).
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(
            summary = "Create a booking",
            description = "Holds the selected seat and creates a PENDING_PAYMENT booking. One seat, one passenger per "
                    + "booking, matching v1.0 (v1.0 never supported multi-passenger bookings)."
    )
    public ResponseEntity<BookingResponse> createBooking(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody CreateBookingRequest request
    ) {
        BookingResponse response = bookingService.createBooking(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @Operation(summary = "List the authenticated user's own bookings")
    public ResponseEntity<List<BookingResponse>> getMyBookings(@AuthenticationPrincipal AppUserPrincipal principal) {
        return ResponseEntity.ok(bookingService.getMyBookings(principal.getUserId()));
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "Get a booking by ID", description = "Only the owning user can retrieve their booking.")
    public ResponseEntity<BookingResponse> getBookingById(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long bookingId
    ) {
        return ResponseEntity.ok(bookingService.getBookingById(principal.getUserId(), bookingId));
    }

    @GetMapping("/pnr/{pnr}")
    @Operation(summary = "Get a booking by PNR", description = "Only the owning user can retrieve their booking.")
    public ResponseEntity<BookingResponse> getBookingByPnr(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable String pnr
    ) {
        return ResponseEntity.ok(bookingService.getBookingByPnr(principal.getUserId(), pnr));
    }

    @DeleteMapping("/{bookingId}")
    @Operation(
            summary = "Cancel a booking",
            description = "Only valid while the booking is PENDING_PAYMENT (mirrors PaymentConsole's cancel path). "
                    + "Releases the held seat back to AVAILABLE."
    )
    public ResponseEntity<Void> cancelBooking(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long bookingId
    ) {
        bookingService.cancelBooking(principal.getUserId(), bookingId);
        return ResponseEntity.noContent().build();
    }

}
