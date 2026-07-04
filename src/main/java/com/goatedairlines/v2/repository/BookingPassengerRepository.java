package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.BookingPassenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA replacement for v1.0's {@code BookingPassengerRepository} /
 * {@code BookingPassengerRepositoryImpl}.
 */
@Repository
public interface BookingPassengerRepository extends JpaRepository<BookingPassenger, Long> {

    @Query("""
            SELECT bp FROM BookingPassenger bp
            WHERE bp.booking.bookingId = :bookingId
            """)
    List<BookingPassenger> findByBookingId(@Param("bookingId") Long bookingId);

}
