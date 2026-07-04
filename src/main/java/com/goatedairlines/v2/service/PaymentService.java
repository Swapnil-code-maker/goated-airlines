package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.request.CreatePaymentRequest;
import com.goatedairlines.v2.dto.response.PaymentResponse;

/**
 * Port of v1.0's {@code PaymentService} + the attempt/validation
 * orchestration from {@code PaymentConsole}.
 *
 * <p><b>Design note on retries:</b> v1.0's "3 attempts, then offer to
 * cancel" behavior was an in-memory loop counter inside a single console
 * session ({@code PaymentConsole.start()}) - there's no {@code attempts}
 * column anywhere in the schema, and each retry simply overwrote the same
 * {@code payments} row (it's UNIQUE on {@code booking_id}). That was never
 * a persisted invariant, so {@link #processPayment} intentionally processes
 * exactly one attempt per call and returns SUCCESS or FAILED; the
 * 3-attempts-then-offer-cancel UX is now the frontend's job (calling this
 * endpoint up to 3 times, then calling
 * {@code DELETE /api/bookings/{id}/cancel} if it gives up) - the same
 * responsibility split v1.0 had between {@code PaymentConsole}'s loop and
 * {@code BookingService.cancelBooking}, just moved from console to
 * browser.</p>
 */
public interface PaymentService {

    PaymentResponse processPayment(Long userId, CreatePaymentRequest request);

    PaymentResponse getPaymentByBookingId(Long requestingUserId, Long bookingId);

}
