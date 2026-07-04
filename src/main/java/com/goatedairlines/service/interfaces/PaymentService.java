package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentService {

    /**
     * Validates and saves a new payment.
     */
    Payment savePayment(Payment payment);

    /**
     * Find payment by ID.
     */
    Optional<Payment> getPaymentById(Integer paymentId);

    /**
     * Find payment for a booking.
     */
    Optional<Payment> getPaymentByBookingId(Integer bookingId);

    /**
     * Returns all payments.
     */
    List<Payment> getAllPayments();

    /**
     * Update payment.
     */
    Payment updatePayment(Payment payment);

    /**
     * Delete payment.
     */
    boolean deletePayment(Integer paymentId);

}
