package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA replacement for v1.0's {@code BookingRepository} /
 * {@code BookingRepositoryImpl}.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    boolean existsByPnr(String pnr);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.user.userId = :userId
            ORDER BY b.bookingDate DESC
            """)
    List<Booking> findByUserId(@Param("userId") Long userId);

}
