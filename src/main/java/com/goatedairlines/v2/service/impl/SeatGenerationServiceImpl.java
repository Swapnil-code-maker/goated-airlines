package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.entity.Flight;
import com.goatedairlines.v2.entity.Seat;
import com.goatedairlines.v2.enums.SeatClass;
import com.goatedairlines.v2.enums.SeatStatus;
import com.goatedairlines.v2.repository.SeatRepository;
import com.goatedairlines.v2.service.SeatGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Port of v1.0's {@code SeatSeeder}. The row ranges, seat classes, and
 * price multipliers below are copied verbatim; only the persistence
 * mechanism changed (JPA batch save instead of one JDBC INSERT per seat).
 */
@Service
@RequiredArgsConstructor
public class SeatGenerationServiceImpl implements SeatGenerationService {

    private static final String COLUMNS = "ABCDEF";

    private final SeatRepository seatRepository;

    @Override
    @Transactional
    public List<Seat> generateSeatsForFlight(Flight flight) {
        List<Seat> seats = new ArrayList<>();

        seats.addAll(buildRows(flight, 1, 1, SeatClass.FIRST_CLASS, new BigDecimal("2.00")));
        seats.addAll(buildRows(flight, 2, 5, SeatClass.BUSINESS, new BigDecimal("1.50")));
        seats.addAll(buildRows(flight, 6, 10, SeatClass.PREMIUM_ECONOMY, new BigDecimal("1.25")));
        seats.addAll(buildRows(flight, 11, 30, SeatClass.ECONOMY, new BigDecimal("1.00")));

        return seatRepository.saveAll(seats);
    }

    private List<Seat> buildRows(Flight flight, int startRow, int endRow, SeatClass seatClass, BigDecimal priceMultiplier) {
        List<Seat> rows = new ArrayList<>();

        for (int row = startRow; row <= endRow; row++) {
            for (char column : COLUMNS.toCharArray()) {
                rows.add(Seat.builder()
                        .flight(flight)
                        .seatNumber(row + String.valueOf(column))
                        .seatClass(seatClass)
                        .seatStatus(SeatStatus.AVAILABLE)
                        .priceMultiplier(priceMultiplier)
                        .build());
            }
        }

        return rows;
    }

}
