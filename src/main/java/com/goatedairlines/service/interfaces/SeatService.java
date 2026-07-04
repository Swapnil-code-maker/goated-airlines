package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Seat;

import java.util.List;
import java.util.Optional;

public interface SeatService {

    /**
     * Save a new seat.
     */
    Seat saveSeat(Seat seat);

    /**
     * Find seat by ID.
     */
    Optional<Seat> getSeatById(Integer seatId);

    /**
     * Get all seats.
     */
    List<Seat> getAllSeats();

    /**
     * Update seat.
     */
    Seat updateSeat(Seat seat);

    /**
     * Delete seat.
     */
    boolean deleteSeat(Integer seatId);

    /**
     * Get all seats for a flight.
     */
    List<Seat> getSeatsByFlight(Integer flightId);

    /**
     * Get only available seats for a flight.
     */
    List<Seat> getAvailableSeats(Integer flightId);

    /**
     * Check whether a seat already exists.
     */
    boolean seatExists(Integer flightId, String seatNumber);
}