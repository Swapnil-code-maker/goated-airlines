package com.goatedairlines.service.impl;

import com.goatedairlines.enums.BookingStatus;
import com.goatedairlines.enums.SeatStatus;
import com.goatedairlines.model.Booking;
import com.goatedairlines.model.BookingPassenger;
import com.goatedairlines.model.Seat;
import com.goatedairlines.repository.interfaces.BookingPassengerRepository;
import com.goatedairlines.repository.interfaces.BookingRepository;
import com.goatedairlines.repository.interfaces.SeatRepository;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.util.PnrGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;

    private final SeatRepository seatRepository;

    private final BookingPassengerRepository bookingPassengerRepository;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            SeatRepository seatRepository,
            BookingPassengerRepository bookingPassengerRepository
    ) {

        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.bookingPassengerRepository = bookingPassengerRepository;

    }

    @Override
    public Booking createBooking(
            Booking booking,
            BookingPassenger passenger
    ) {

        validateBooking(booking);
        validatePassenger(passenger);

        if (passenger.getSeatId() == null) {

            throw new IllegalArgumentException(
                    "Seat ID is required."
            );

        }

        Seat seat =
                validateSeatAvailability(
                        passenger.getSeatId(),
                        booking.getFlightId()
                );

        seat.setSeatStatus(SeatStatus.HELD);
        seatRepository.update(seat);

        booking.setPnr(generateUniquePnr());
        booking.setBookingStatus(BookingStatus.PENDING_PAYMENT);
        booking.setBookingDate(LocalDateTime.now());
        booking.setWaitlistPosition(null);

        Booking savedBooking;

        try {

            savedBooking = bookingRepository.save(booking);

        } catch (RuntimeException exception) {

            seat.setSeatStatus(SeatStatus.AVAILABLE);
            seatRepository.update(seat);

            throw exception;

        }

        passenger.setBookingId(
                savedBooking.getBookingId()
        );

        try {

            bookingPassengerRepository.save(passenger);

        } catch (RuntimeException exception) {

            seat.setSeatStatus(SeatStatus.AVAILABLE);
            seatRepository.update(seat);

            bookingRepository.delete(
                    savedBooking.getBookingId()
            );

            throw exception;

        }

        return savedBooking;

    }

    private String generateUniquePnr() {

        String pnr;
        int attempts = 0;

        do {

            pnr = PnrGenerator.generate();
            attempts++;

        } while (bookingRepository.findByPnr(pnr).isPresent()
                && attempts < 5);

        return pnr;

    }

    @Override
    public Optional<Booking> getBookingById(Integer bookingId) {

        if (bookingId == null || bookingId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );

        }

        return bookingRepository.findById(bookingId);

    }

    @Override
    public Optional<Booking> getBookingByPnr(String pnr) {

        if (pnr == null || pnr.isBlank()) {

            throw new IllegalArgumentException(
                    "PNR cannot be empty."
            );

        }

        return bookingRepository.findByPnr(pnr);

    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsByUser(Integer userId) {

        if (userId == null || userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user ID."
            );

        }

        return bookingRepository.findByUserId(userId);

    }

    @Override
    public List<Booking> getBookingsByFlight(Integer flightId) {

        if (flightId == null || flightId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid flight ID."
            );

        }

        return bookingRepository.findByFlightId(flightId);

    }

    @Override
    public Booking updateBooking(Booking booking) {

        if (booking == null) {

            throw new IllegalArgumentException(
                    "Booking cannot be null."
            );

        }

        if (booking.getBookingId() == null
                || booking.getBookingId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );

        }

        Booking existingBooking =
                bookingRepository.findById(
                        booking.getBookingId()
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Booking not found."
                        )
                );

        if (booking.getPnr() == null
                || booking.getPnr().isBlank()) {

            booking.setPnr(existingBooking.getPnr());

        }

        if (booking.getUserId() == null) {
            booking.setUserId(existingBooking.getUserId());
        }

        if (booking.getFlightId() == null) {
            booking.setFlightId(existingBooking.getFlightId());
        }

        if (booking.getBookingStatus() == null) {

            booking.setBookingStatus(
                    existingBooking.getBookingStatus()
            );

        }

        if (booking.getBookingDate() == null) {

            booking.setBookingDate(
                    existingBooking.getBookingDate()
            );

        }

        if (booking.getWaitlistPosition() == null) {

            booking.setWaitlistPosition(
                    existingBooking.getWaitlistPosition()
            );

        }

        return bookingRepository.update(booking);

    }

    @Override
    public Booking confirmBooking(Integer bookingId) {

        if (bookingId == null || bookingId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );

        }

        Booking booking =
                bookingRepository.findById(bookingId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Booking not found."
                                )
                        );

        booking.setBookingStatus(BookingStatus.CONFIRMED);

        Booking confirmedBooking =
                bookingRepository.update(booking);

        List<BookingPassenger> passengers =
                bookingPassengerRepository.findByBookingId(bookingId);

        for (BookingPassenger passenger : passengers) {

            seatRepository.findById(
                    passenger.getSeatId()
            ).ifPresent(seat -> {

                seat.setSeatStatus(SeatStatus.BOOKED);
                seatRepository.update(seat);

            });

        }

        return confirmedBooking;

    }

    @Override
    public boolean cancelBooking(Integer bookingId) {

        if (bookingId == null || bookingId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );

        }

        Booking booking =
                bookingRepository.findById(bookingId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Booking not found."
                                )
                        );

        List<BookingPassenger> passengers =
                bookingPassengerRepository.findByBookingId(bookingId);

        for (BookingPassenger passenger : passengers) {

            seatRepository.findById(
                    passenger.getSeatId()
            ).ifPresent(seat -> {

                seat.setSeatStatus(SeatStatus.AVAILABLE);
                seatRepository.update(seat);

            });

        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.update(booking);

        return true;

    }

    private void validateBooking(Booking booking) {

        if (booking == null) {

            throw new IllegalArgumentException(
                    "Booking cannot be null."
            );

        }

        if (booking.getUserId() == null) {

            throw new IllegalArgumentException(
                    "User ID is required."
            );

        }

        if (booking.getFlightId() == null) {

            throw new IllegalArgumentException(
                    "Flight ID is required."
            );

        }

    }

    private void validatePassenger(BookingPassenger passenger) {

        if (passenger == null) {

            throw new IllegalArgumentException(
                    "Passenger cannot be null."
            );

        }

        if (passenger.getPassengerName() == null
                || passenger.getPassengerName().isBlank()) {

            throw new IllegalArgumentException(
                    "Passenger name is required."
            );

        }

        if (passenger.getAge() == null
                || passenger.getAge() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid passenger age."
            );

        }

        if (passenger.getGender() == null) {

            throw new IllegalArgumentException(
                    "Passenger gender is required."
            );

        }

        if (passenger.getPassengerType() == null) {

            throw new IllegalArgumentException(
                    "Passenger type is required."
            );

        }

    }

    private Seat validateSeatAvailability(
            Integer seatId,
            Integer flightId
    ) {

        Seat seat =
                seatRepository.findById(seatId)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Seat not found."
                                )
                        );

        if (!seat.getFlightId().equals(flightId)) {

            throw new IllegalArgumentException(
                    "Selected seat does not belong to the selected flight."
            );

        }

        if (seat.getSeatStatus() != SeatStatus.AVAILABLE) {

            throw new IllegalArgumentException(
                    "Selected seat is no longer available."
            );

        }

        return seat;

    }

}
