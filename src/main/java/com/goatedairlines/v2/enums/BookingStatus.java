package com.goatedairlines.v2.enums;

/**
 * Lifecycle states of a {@code Booking}. Mirrors v1.0's
 * {@code com.goatedairlines.enums.BookingStatus} exactly.
 */
public enum BookingStatus {

    /** Seat is held; booking created but payment not yet completed. */
    PENDING_PAYMENT,

    /** Payment succeeded; seat is booked. */
    CONFIRMED,

    /** Reserved for future waitlist support (not yet used by v2.0 flows). */
    WAITLISTED,

    /** Booking was cancelled (explicitly, or after payment failure). */
    CANCELLED

}
