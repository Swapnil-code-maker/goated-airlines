package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Seat;

import java.util.List;
import java.util.Optional;

public interface SeatRepository {

    Seat save(Seat seat);

    Optional<Seat> findById(Integer seatId);

    List<Seat> findAll();

    Seat update(Seat seat);

    boolean delete(Integer seatId);

    /**
     * Returns all seats for a flight.
     */
    List<Seat> findByFlightId(Integer flightId);

    /**
     * Finds a seat by flight and seat number.
     */
    Optional<Seat> findByFlightIdAndSeatNumber(
            Integer flightId,
            String seatNumber
    );

}