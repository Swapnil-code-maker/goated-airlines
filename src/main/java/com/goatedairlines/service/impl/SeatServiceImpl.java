package com.goatedairlines.service.impl;

import com.goatedairlines.enums.SeatStatus;
import com.goatedairlines.model.Seat;
import com.goatedairlines.repository.interfaces.SeatRepository;
import com.goatedairlines.service.interfaces.SeatService;

import java.util.List;
import java.util.Optional;

public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;

    public SeatServiceImpl(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @Override
    public Seat saveSeat(Seat seat) {

        if (seat == null) {
            throw new IllegalArgumentException("Seat cannot be null.");
        }

        return seatRepository.save(seat);
    }

    @Override
    public Optional<Seat> getSeatById(Integer seatId) {

        if (seatId == null || seatId <= 0) {
            throw new IllegalArgumentException("Invalid seat ID.");
        }

        return seatRepository.findById(seatId);
    }

    @Override
    public List<Seat> getAllSeats() {
        return seatRepository.findAll();
    }

    @Override
    public Seat updateSeat(Seat seat) {

        if (seat == null) {
            throw new IllegalArgumentException("Seat cannot be null.");
        }

        return seatRepository.update(seat);
    }

    @Override
    public boolean deleteSeat(Integer seatId) {

        if (seatId == null || seatId <= 0) {
            throw new IllegalArgumentException("Invalid seat ID.");
        }

        return seatRepository.delete(seatId);
    }

    @Override
    public List<Seat> getSeatsByFlight(Integer flightId) {

        if (flightId == null || flightId <= 0) {
            throw new IllegalArgumentException("Invalid flight ID.");
        }

        return seatRepository.findByFlightId(flightId);
    }

    @Override
    public List<Seat> getAvailableSeats(Integer flightId) {

        return getSeatsByFlight(flightId)
                .stream()
                .filter(seat -> seat.getSeatStatus() == SeatStatus.AVAILABLE)
                .toList();
    }

    @Override
    public boolean seatExists(Integer flightId, String seatNumber) {

        return seatRepository
                .findByFlightIdAndSeatNumber(flightId, seatNumber)
                .isPresent();
    }
}