package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA replacement for v1.0's {@code TicketRepository} /
 * {@code TicketRepositoryImpl}.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    boolean existsByTicketNumber(String ticketNumber);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.booking.bookingId = :bookingId
            """)
    Optional<Ticket> findByBookingId(@Param("bookingId") Long bookingId);

    @Query("""
            SELECT t FROM Ticket t
            WHERE t.booking.pnr = :pnr
            """)
    Optional<Ticket> findByBookingPnr(@Param("pnr") String pnr);

}
