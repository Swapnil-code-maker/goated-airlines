package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA replacement for v1.0's {@code SeatRepository} /
 * {@code SeatRepositoryImpl}.
 *
 * <p><b>Improvement over v1.0:</b> v1.0 was a single-user console
 * application, so "check seat is AVAILABLE, then set it to HELD" could
 * never race. A REST API can receive two booking requests for the same
 * seat at the same instant, so {@link #findByIdForUpdate} takes a
 * pessimistic write lock, used by {@code BookingServiceImpl.createBooking}
 * to make the check-then-hold sequence atomic.</p>
 */
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    @Query("""
            SELECT s FROM Seat s
            WHERE s.flight.flightId = :flightId
            ORDER BY s.seatNumber ASC
            """)
    List<Seat> findByFlightId(@Param("flightId") Long flightId);

    @Query("""
            SELECT s FROM Seat s
            WHERE s.flight.flightId = :flightId
              AND s.seatNumber = :seatNumber
            """)
    Optional<Seat> findByFlightIdAndSeatNumber(
            @Param("flightId") Long flightId,
            @Param("seatNumber") String seatNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.seatId = :seatId")
    Optional<Seat> findByIdForUpdate(@Param("seatId") Long seatId);

}
