package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    /**
     * Save a new booking.
     */
    Booking save(Booking booking);

    /**
     * Find booking by ID.
     */
    Optional<Booking> findById(Integer bookingId);

    /**
     * Find booking using PNR.
     */
    Optional<Booking> findByPnr(String pnr);

    /**
     * Returns all bookings.
     */
    List<Booking> findAll();

    /**
     * Returns all bookings of a user.
     */
    List<Booking> findByUserId(Integer userId);

    /**
     * Returns all bookings of a flight.
     */
    List<Booking> findByFlightId(Integer flightId);

    /**
     * Update booking.
     */
    Booking update(Booking booking);

    /**
     * Delete booking.
     */
    boolean delete(Integer bookingId);

}