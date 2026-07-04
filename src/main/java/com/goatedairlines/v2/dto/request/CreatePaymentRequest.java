package com.goatedairlines.v2.dto.request;

import com.goatedairlines.v2.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload for {@code POST /api/payments}.
 *
 * <p>Field-level presence/format is validated here for basic shape; the
 * per-method format rules (UPI pattern, 16-digit card + MM/YY expiry +
 * 3-digit CVV, one of 4 recognized banks) are cross-field business rules
 * ported verbatim from v1.0's {@code PaymentConsole.collectAndValidatePaymentDetails}
 * and live in {@code PaymentServiceImpl}, consistent with keeping business
 * logic out of the controller/DTO layer.</p>
 *
 * <p>{@code bankCode} replaces v1.0's numeric menu choice ("1"-"4") with a
 * named code ({@code SBI}, {@code HDFC}, {@code ICICI}, {@code AXIS}) - a
 * numbered terminal menu doesn't translate to a stable API contract, but
 * the same four banks are preserved.</p>
 */
public record CreatePaymentRequest(

        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Size(max = 100)
        String upiId,

        @Size(max = 20)
        String cardNumber,

        @Size(max = 5)
        String cardExpiry,

        @Size(max = 4)
        String cardCvv,

        @Size(max = 10)
        String bankCode

) {
}
