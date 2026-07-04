package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA replacement for v1.0's {@code PaymentRepository} /
 * {@code PaymentRepositoryImpl}. {@code payments.booking_id} is UNIQUE, so
 * {@link #findByBookingId} returns at most one row - mirrored by
 * {@code PaymentServiceImpl}'s upsert-on-retry behavior, ported from
 * v1.0's {@code PaymentConsole.savePaymentAttempt}.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            SELECT p FROM Payment p
            WHERE p.booking.bookingId = :bookingId
            """)
    Optional<Payment> findByBookingId(@Param("bookingId") Long bookingId);

}
