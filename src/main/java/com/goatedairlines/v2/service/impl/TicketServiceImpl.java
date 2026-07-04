package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.entity.Booking;
import com.goatedairlines.v2.entity.BookingPassenger;
import com.goatedairlines.v2.entity.Payment;
import com.goatedairlines.v2.entity.Ticket;
import com.goatedairlines.v2.exception.ConflictException;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.TicketMapper;
import com.goatedairlines.v2.repository.BookingPassengerRepository;
import com.goatedairlines.v2.repository.PaymentRepository;
import com.goatedairlines.v2.repository.TicketRepository;
import com.goatedairlines.v2.service.TicketService;
import com.goatedairlines.v2.util.FareCalculator;
import com.goatedairlines.v2.util.TicketNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Port of v1.0's {@code TicketServiceImpl} and the generation logic from
 * {@code TicketGenerator}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private static final int MAX_TICKET_NUMBER_ATTEMPTS = 5;

    private final TicketRepository ticketRepository;
    private final BookingPassengerRepository bookingPassengerRepository;
    private final PaymentRepository paymentRepository;
    private final TicketMapper ticketMapper;

    @Override
    @Transactional
    public TicketResponse issueTicket(Booking booking, BookingPassenger passenger) {
        if (ticketRepository.findByBookingId(booking.getBookingId()).isPresent()) {
            throw new ConflictException("A ticket has already been issued for this booking.");
        }

        Ticket ticket = Ticket.builder()
                .booking(booking)
                .ticketNumber(generateUniqueTicketNumber())
                .issueDate(LocalDateTime.now())
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Issued ticket id={} number={} for bookingId={}",
                savedTicket.getTicketId(), savedTicket.getTicketNumber(), booking.getBookingId());

        BigDecimal fareAmount = resolveFareAmount(booking, passenger);
        return ticketMapper.toResponse(savedTicket, passenger, fareAmount);
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getTicketByPnr(Long requestingUserId, String pnr) {
        Ticket ticket = ticketRepository.findByBookingPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found for PNR " + pnr));

        Booking booking = ticket.getBooking();
        if (!booking.getUser().getUserId().equals(requestingUserId)) {
            // 404, not 403 - see BookingServiceImpl.assertOwnership for why.
            throw new ResourceNotFoundException("Ticket not found for PNR " + pnr);
        }

        BookingPassenger passenger = bookingPassengerRepository.findByBookingId(booking.getBookingId())
                .stream()
                .findFirst()
                .orElse(null);

        BigDecimal fareAmount = resolveFareAmount(booking, passenger);
        return ticketMapper.toResponse(ticket, passenger, fareAmount);
    }

    /**
     * Mirrors v1.0's TicketGenerator.printBoardingPass: prefer the actual
     * stored Payment.amount; fall back to a freshly computed
     * baseFare * priceMultiplier only if no payment record exists.
     */
    private BigDecimal resolveFareAmount(Booking booking, BookingPassenger passenger) {
        return paymentRepository.findByBookingId(booking.getBookingId())
                .map(Payment::getAmount)
                .orElseGet(() -> {
                    if (passenger == null || passenger.getSeat() == null) {
                        return null;
                    }
                    return FareCalculator.calculate(booking.getFlight().getBaseFare(), passenger.getSeat().getPriceMultiplier());
                });
    }

    private String generateUniqueTicketNumber() {
        String ticketNumber;
        int attempts = 0;
        do {
            ticketNumber = TicketNumberGenerator.generate();
            attempts++;
            if (attempts >= MAX_TICKET_NUMBER_ATTEMPTS) {
                break;
            }
        } while (ticketRepository.existsByTicketNumber(ticketNumber));
        return ticketNumber;
    }

}
