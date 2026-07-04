package com.goatedairlines.v2.repository;

import com.goatedairlines.v2.entity.Flight;
import com.goatedairlines.v2.enums.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA replacement for v1.0's {@code FlightRepository} /
 * {@code FlightRepositoryImpl}.
 *
 * <p>{@link #searchFlights} reproduces v1.0's exact search semantics:
 * departure airport, arrival airport, and an exact departure <em>date</em>
 * match (not a datetime range) restricted to {@code SCHEDULED} flights,
 * ordered by departure time. v1.0 expressed the date match as
 * {@code DATE(departure_time) = ?}; the JPQL version below uses a
 * half-open {@code [startOfDay, endOfDay)} range instead purely so the
 * query can use the index on {@code departure_time} rather than wrapping
 * every row in a {@code DATE(...)} function call - the set of rows
 * returned is identical.</p>
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    @Query("""
            SELECT f FROM Flight f
            WHERE f.departureAirport.airportId = :departureAirportId
              AND f.arrivalAirport.airportId = :arrivalAirportId
              AND f.departureTime >= :startOfDay
              AND f.departureTime < :endOfDay
              AND f.flightStatus = :status
            ORDER BY f.departureTime ASC
            """)
    List<Flight> searchFlights(
            @Param("departureAirportId") Long departureAirportId,
            @Param("arrivalAirportId") Long arrivalAirportId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("status") FlightStatus status
    );

    List<Flight> findAllByOrderByDepartureTimeAsc();

    boolean existsByFlightNumberIgnoreCase(String flightNumber);

}
