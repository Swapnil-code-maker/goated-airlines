package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(Integer paymentId);

    Optional<Payment> findByBookingId(Integer bookingId);

    List<Payment> findAll();

    Payment update(Payment payment);

    boolean delete(Integer paymentId);
}