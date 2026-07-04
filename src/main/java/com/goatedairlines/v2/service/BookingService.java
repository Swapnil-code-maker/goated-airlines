package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.request.CreateBookingRequest;
import com.goatedairlines.v2.dto.response.BookingResponse;

import java.util.List;

/**
 * Port of v1.0's {@code BookingService} - the core booking workflow
 * (hold seat -&gt; create booking -&gt; confirm on payment -&gt; cancel on
 * failure/request).
 *
 * <p>Ownership: {@link #getBookingById}, {@link #getBookingByPnr}, and
 * {@link #cancelBooking} all check that the requesting user owns the
 * booking and throw if not. v1.0 never needed this check - its console
 * only ever showed the current session's own bookings - but a REST API
 * exposes these by ID/PNR to any authenticated caller, so ownership must
 * be enforced explicitly. {@link #getAllBookings()} is the ADMIN-only
 * escape hatch that bypasses the ownership check.</p>
 */
public interface BookingService {

    BookingResponse createBooking(Long userId, CreateBookingRequest request);

    BookingResponse getBookingById(Long requestingUserId, Long bookingId);

    BookingResponse getBookingByPnr(Long requestingUserId, String pnr);

    List<BookingResponse> getMyBookings(Long userId);

    List<BookingResponse> getAllBookings();

    void cancelBooking(Long requestingUserId, Long bookingId);

    /**
     * Called by {@code PaymentService} after a successful payment. Not
     * exposed directly on any controller.
     */
    void confirmBooking(Long bookingId);

}
