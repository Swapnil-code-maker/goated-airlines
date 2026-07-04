package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.request.CreatePaymentRequest;
import com.goatedairlines.v2.dto.response.PaymentResponse;
import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.entity.Booking;
import com.goatedairlines.v2.entity.BookingPassenger;
import com.goatedairlines.v2.entity.Payment;
import com.goatedairlines.v2.enums.BookingStatus;
import com.goatedairlines.v2.enums.PaymentStatus;
import com.goatedairlines.v2.exception.ConflictException;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.PaymentMapper;
import com.goatedairlines.v2.repository.BookingPassengerRepository;
import com.goatedairlines.v2.repository.BookingRepository;
import com.goatedairlines.v2.repository.PaymentRepository;
import com.goatedairlines.v2.service.BookingService;
import com.goatedairlines.v2.service.PaymentService;
import com.goatedairlines.v2.service.TicketService;
import com.goatedairlines.v2.util.FareCalculator;
import com.goatedairlines.v2.util.TransactionReferenceGenerator;
import com.goatedairlines.v2.validator.PaymentDetailValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Port of v1.0's {@code PaymentServiceImpl} + the orchestration logic from
 * {@code PaymentConsole}. Per-method format validation itself lives in
 * {@link PaymentDetailValidator} (ported verbatim from
 * {@code PaymentConsole.collectAndValidatePaymentDetails}).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final BookingRepository bookingRepository;
    private final BookingPassengerRepository bookingPassengerRepository;
    private final PaymentRepository paymentRepository;
    private final BookingService bookingService;
    private final TicketService ticketService;
    private final PaymentMapper paymentMapper;
    private final PaymentDetailValidator paymentDetailValidator;

    @Override
    @Transactional
    public PaymentResponse processPayment(Long userId, CreatePaymentRequest request) {
        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (!booking.getUser().getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Booking not found.");
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new ConflictException("Booking is not awaiting payment.");
        }

        BookingPassenger passenger = bookingPassengerRepository.findByBookingId(booking.getBookingId())
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No passenger found for this booking."));

        var fareAmount = FareCalculator.calculate(
                booking.getFlight().getBaseFare(),
                passenger.getSeat().getPriceMultiplier()
        );

        boolean isValid = paymentDetailValidator.isValid(request);
        // A transaction reference is generated for both successful AND
        // failed attempts, matching PaymentConsole.generateTransactionReference
        // exactly (it was called unconditionally, before the success check).
        String transactionReference = TransactionReferenceGenerator.generate();

        Payment payment = paymentRepository.findByBookingId(booking.getBookingId())
                .orElseGet(() -> Payment.builder().booking(booking).build());

        payment.setAmount(fareAmount);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentStatus(isValid ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        payment.setTransactionReference(transactionReference);
        payment.setPaymentTime(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        TicketResponse ticket = null;
        if (isValid) {
            bookingService.confirmBooking(booking.getBookingId());
            ticket = ticketService.issueTicket(booking, passenger);
            log.info("Payment succeeded for bookingId={} txnRef={}", booking.getBookingId(), transactionReference);
        } else {
            log.info("Payment failed for bookingId={} txnRef={} method={}",
                    booking.getBookingId(), transactionReference, request.paymentMethod());
        }

        return paymentMapper.toResponse(savedPayment, ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long requestingUserId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (!booking.getUser().getUserId().equals(requestingUserId)) {
            throw new ResourceNotFoundException("Booking not found.");
        }

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for this booking."));

        TicketResponse ticket = null;
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            ticket = ticketService.getTicketByPnr(requestingUserId, booking.getPnr());
        }

        return paymentMapper.toResponse(payment, ticket);
    }

}
