package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.request.CreateFlightRequest;
import com.goatedairlines.v2.dto.response.FlightResponse;
import com.goatedairlines.v2.entity.Airport;
import com.goatedairlines.v2.entity.Flight;
import com.goatedairlines.v2.enums.FlightStatus;
import com.goatedairlines.v2.exception.BadRequestException;
import com.goatedairlines.v2.exception.ConflictException;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.FlightMapper;
import com.goatedairlines.v2.repository.AirportRepository;
import com.goatedairlines.v2.repository.FlightRepository;
import com.goatedairlines.v2.service.FlightService;
import com.goatedairlines.v2.service.SeatGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Port of v1.0's {@code FlightServiceImpl}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FlightServiceImpl implements FlightService {

    private static final int TOTAL_SEATS = 180;

    private final FlightRepository flightRepository;
    private final AirportRepository airportRepository;
    private final SeatGenerationService seatGenerationService;
    private final FlightMapper flightMapper;

    @Override
    @Transactional(readOnly = true)
    public List<FlightResponse> getAllFlights() {
        return flightRepository.findAllByOrderByDepartureTimeAsc().stream()
                .map(flightMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightResponse> searchFlights(String fromAirportCode, String toAirportCode, LocalDate departureDate) {
        Airport departureAirport = airportRepository.findByAirportCode(fromAirportCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Unknown departure airport: " + fromAirportCode));
        Airport arrivalAirport = airportRepository.findByAirportCode(toAirportCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Unknown arrival airport: " + toAirportCode));

        if (departureAirport.getAirportId().equals(arrivalAirport.getAirportId())) {
            throw new BadRequestException("Departure and arrival airports must be different.");
        }

        LocalDateTime startOfDay = departureDate.atStartOfDay();
        LocalDateTime endOfDay = departureDate.plusDays(1).atStartOfDay();

        return flightRepository.searchFlights(
                        departureAirport.getAirportId(),
                        arrivalAirport.getAirportId(),
                        startOfDay,
                        endOfDay,
                        FlightStatus.SCHEDULED
                ).stream()
                .map(flightMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FlightResponse getFlightById(Long flightId) {
        return flightMapper.toResponse(getFlightEntity(flightId));
    }

    @Override
    @Transactional
    public FlightResponse createFlight(CreateFlightRequest request) {
        if (flightRepository.existsByFlightNumberIgnoreCase(request.flightNumber())) {
            throw new ConflictException("Flight number '" + request.flightNumber() + "' already exists.");
        }

        Airport departureAirport = airportRepository.findById(request.departureAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Departure airport not found."));
        Airport arrivalAirport = airportRepository.findById(request.arrivalAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Arrival airport not found."));

        if (departureAirport.getAirportId().equals(arrivalAirport.getAirportId())) {
            throw new BadRequestException("Departure and arrival airports must be different.");
        }
        if (!request.arrivalTime().isAfter(request.departureTime())) {
            throw new BadRequestException("Arrival time must be after departure time.");
        }

        Flight flight = Flight.builder()
                .flightNumber(request.flightNumber().toUpperCase())
                .departureAirport(departureAirport)
                .arrivalAirport(arrivalAirport)
                .departureTime(request.departureTime())
                .arrivalTime(request.arrivalTime())
                .baseFare(request.baseFare())
                .flightStatus(FlightStatus.SCHEDULED)
                .totalSeats(TOTAL_SEATS)
                .build();

        Flight saved = flightRepository.save(flight);
        seatGenerationService.generateSeatsForFlight(saved);

        log.info("Admin created flight id={} number={}", saved.getFlightId(), saved.getFlightNumber());
        return flightMapper.toResponse(saved);
    }

    private Flight getFlightEntity(Long flightId) {
        return flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found."));
    }

}
