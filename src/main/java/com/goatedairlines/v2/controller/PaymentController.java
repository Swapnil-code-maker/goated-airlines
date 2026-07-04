package com.goatedairlines.v2.controller;

import com.goatedairlines.v2.dto.request.CreatePaymentRequest;
import com.goatedairlines.v2.dto.response.PaymentResponse;
import com.goatedairlines.v2.security.AppUserPrincipal;
import com.goatedairlines.v2.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Port of v1.0's {@code PaymentConsole}. Each call is one payment attempt -
 * see {@code PaymentService}'s Javadoc for why v1.0's 3-attempt loop is now
 * a frontend concern.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(
            summary = "Process a payment attempt for a booking",
            description = "On success: confirms the booking, books the seat, and issues a ticket (returned inline). "
                    + "On failure: the booking remains PENDING_PAYMENT so the client can retry or cancel."
    )
    public ResponseEntity<PaymentResponse> processPayment(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody CreatePaymentRequest request
    ) {
        return ResponseEntity.ok(paymentService.processPayment(principal.getUserId(), request));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get the payment for a booking")
    public ResponseEntity<PaymentResponse> getPaymentByBooking(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long bookingId
    ) {
        return ResponseEntity.ok(paymentService.getPaymentByBookingId(principal.getUserId(), bookingId));
    }

}
