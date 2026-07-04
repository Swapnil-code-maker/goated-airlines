package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.request.CreateBookingRequest;
import com.goatedairlines.v2.dto.response.BookingResponse;
import com.goatedairlines.v2.entity.Booking;
import com.goatedairlines.v2.entity.BookingPassenger;
import com.goatedairlines.v2.entity.Flight;
import com.goatedairlines.v2.entity.Seat;
import com.goatedairlines.v2.entity.User;
import com.goatedairlines.v2.enums.BookingStatus;
import com.goatedairlines.v2.enums.SeatStatus;
import com.goatedairlines.v2.exception.BadRequestException;
import com.goatedairlines.v2.exception.ConflictException;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.BookingMapper;
import com.goatedairlines.v2.repository.BookingPassengerRepository;
import com.goatedairlines.v2.repository.BookingRepository;
import com.goatedairlines.v2.repository.FlightRepository;
import com.goatedairlines.v2.repository.SeatRepository;
import com.goatedairlines.v2.repository.UserRepository;
import com.goatedairlines.v2.service.BookingService;
import com.goatedairlines.v2.util.PnrGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Port of v1.0's {@code BookingServiceImpl} - the heart of the booking
 * workflow, originally spread across {@code BookingServiceImpl.createBooking/
 * confirmBooking/cancelBooking}.
 *
 * <p><b>Improvement over v1.0:</b> v1.0's {@code createBooking} manually
 * reverted the seat to AVAILABLE (and deleted the booking row) in a
 * catch block if the passenger save failed, because each JDBC call wasn't
 * wrapped in a shared transaction. Here the whole method is one
 * {@code @Transactional} boundary, so any failure atomically rolls back
 * every change - including the seat hold - without compensating writes.
 * {@link com.goatedairlines.v2.repository.SeatRepository#findByIdForUpdate}
 * also adds a pessimistic lock so two concurrent requests can never both
 * grab the same seat, a race v1.0's single-user console never faced.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final int MAX_PNR_ATTEMPTS = 5;

    private final BookingRepository bookingRepository;
    private final BookingPassengerRepository bookingPassengerRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, CreateBookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Flight flight = flightRepository.findById(request.flightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found."));

        Seat seat = seatRepository.findByIdForUpdate(request.seatId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found."));

        if (!seat.getFlight().getFlightId().equals(flight.getFlightId())) {
            throw new BadRequestException("Seat does not belong to the selected flight.");
        }

        if (seat.getSeatStatus() != SeatStatus.AVAILABLE) {
            throw new ConflictException("Seat is not available for booking.");
        }

        seat.setSeatStatus(SeatStatus.HELD);
        seatRepository.save(seat);

        Booking booking = Booking.builder()
                .pnr(generateUniquePnr())
                .user(user)
                .flight(flight)
                .bookingStatus(BookingStatus.PENDING_PAYMENT)
                .bookingDate(LocalDateTime.now())
                .waitlistPosition(null)
                .build();
        Booking savedBooking = bookingRepository.save(booking);

        BookingPassenger passenger = BookingPassenger.builder()
                .booking(savedBooking)
                .seat(seat)
                .passengerName(request.passengerName())
                .age(request.age())
                .gender(request.gender())
                .passengerType(request.passengerType())
                .build();
        BookingPassenger savedPassenger = bookingPassengerRepository.save(passenger);

        log.info("Created booking id={} pnr={} for userId={}", savedBooking.getBookingId(), savedBooking.getPnr(), userId);

        return bookingMapper.toResponse(savedBooking, savedPassenger);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long requestingUserId, Long bookingId) {
        Booking booking = findBookingOrThrow(bookingId);
        assertOwnership(booking, requestingUserId);
        return bookingMapper.toResponse(booking, firstPassengerOrNull(bookingId));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingByPnr(Long requestingUserId, String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        assertOwnership(booking, requestingUserId);
        return bookingMapper.toResponse(booking, firstPassengerOrNull(booking.getBookingId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(b -> bookingMapper.toResponse(b, firstPassengerOrNull(b.getBookingId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(b -> bookingMapper.toResponse(b, firstPassengerOrNull(b.getBookingId())))
                .toList();
    }

    @Override
    @Transactional
    public void cancelBooking(Long requestingUserId, Long bookingId) {
        Booking booking = findBookingOrThrow(bookingId);
        assertOwnership(booking, requestingUserId);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new ConflictException("Booking is already cancelled.");
        }
        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            // v1.0 never called cancelBooking on an already-CONFIRMED booking
            // (no refund flow exists anywhere in v1.0); guarding against it
            // explicitly here since a REST endpoint is directly reachable in
            // any order, unlike v1.0's fixed console flow.
            throw new ConflictException("Cannot cancel a booking that has already been confirmed and paid.");
        }

        releaseSeatsForBooking(bookingId);

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        log.info("Cancelled booking id={}", bookingId);
    }

    @Override
    @Transactional
    public void confirmBooking(Long bookingId) {
        Booking booking = findBookingOrThrow(bookingId);

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        for (BookingPassenger passenger : bookingPassengerRepository.findByBookingId(bookingId)) {
            Seat seat = passenger.getSeat();
            seat.setSeatStatus(SeatStatus.BOOKED);
            seatRepository.save(seat);
        }

        log.info("Confirmed booking id={}", bookingId);
    }

    private void releaseSeatsForBooking(Long bookingId) {
        for (BookingPassenger passenger : bookingPassengerRepository.findByBookingId(bookingId)) {
            Seat seat = passenger.getSeat();
            seat.setSeatStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }

    private Booking findBookingOrThrow(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
    }

    private BookingPassenger firstPassengerOrNull(Long bookingId) {
        List<BookingPassenger> passengers = bookingPassengerRepository.findByBookingId(bookingId);
        return passengers.isEmpty() ? null : passengers.get(0);
    }

    /**
     * 404 (not 403) on mismatch: this avoids confirming to a caller that a
     * booking with the given ID/PNR exists at all when it belongs to
     * someone else.
     */
    private void assertOwnership(Booking booking, Long requestingUserId) {
        if (!booking.getUser().getUserId().equals(requestingUserId)) {
            throw new ResourceNotFoundException("Booking not found.");
        }
    }

    private String generateUniquePnr() {
        String pnr;
        int attempts = 0;
        do {
            pnr = PnrGenerator.generate();
            attempts++;
            if (attempts > MAX_PNR_ATTEMPTS) {
                throw new IllegalStateException("Failed to generate a unique PNR after " + MAX_PNR_ATTEMPTS + " attempts.");
            }
        } while (bookingRepository.existsByPnr(pnr));
        return pnr;
    }

}
