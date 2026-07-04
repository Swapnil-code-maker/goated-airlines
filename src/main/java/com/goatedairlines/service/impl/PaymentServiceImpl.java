package com.goatedairlines.service.impl;

import com.goatedairlines.model.Payment;
import com.goatedairlines.repository.interfaces.PaymentRepository;
import com.goatedairlines.service.interfaces.PaymentService;

import java.util.List;
import java.util.Optional;

public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public Payment savePayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        if (payment.getBookingId() == null) {
            throw new IllegalArgumentException("Booking ID is required.");
        }

        if (payment.getAmount() == null) {
            throw new IllegalArgumentException("Payment amount is required.");
        }

        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method is required.");
        }

        if (payment.getPaymentStatus() == null) {
            throw new IllegalArgumentException("Payment status is required.");
        }

        return paymentRepository.save(payment);
    }

    @Override
    public Optional<Payment> getPaymentById(Integer paymentId) {

        if (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }

        return paymentRepository.findById(paymentId);
    }

    @Override
    public Optional<Payment> getPaymentByBookingId(Integer bookingId) {

        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException("Invalid booking ID.");
        }

        return paymentRepository.findByBookingId(bookingId);
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public Payment updatePayment(Payment payment) {

        if (payment == null || payment.getPaymentId() == null) {
            throw new IllegalArgumentException("Invalid payment.");
        }

        return paymentRepository.update(payment);
    }

    @Override
    public boolean deletePayment(Integer paymentId) {

        if (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }

        return paymentRepository.delete(paymentId);
    }

}
