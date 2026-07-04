package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Booking;
import com.goatedairlines.model.BookingPassenger;

import java.util.List;
import java.util.Optional;

public interface BookingService {

    Booking createBooking(
            Booking booking,
            BookingPassenger passenger
    );

    Optional<Booking> getBookingById(Integer bookingId);

    Optional<Booking> getBookingByPnr(String pnr);

    List<Booking> getAllBookings();

    List<Booking> getBookingsByUser(Integer userId);

    List<Booking> getBookingsByFlight(Integer flightId);

    Booking updateBooking(Booking booking);

    /**
     * Confirms a PENDING_PAYMENT booking after successful payment.
     * Marks the booking as CONFIRMED and its held seat(s) as BOOKED.
     */
    Booking confirmBooking(Integer bookingId);

    boolean cancelBooking(Integer bookingId);

}