package com.goatedairlines.v2.service;

import com.goatedairlines.v2.entity.Flight;
import com.goatedairlines.v2.entity.Seat;

import java.util.List;

/**
 * Port of v1.0's {@code com.goatedairlines.util.SeatSeeder}. Generates the
 * fixed seat plan for a newly created flight: row 1 FIRST_CLASS, rows 2-5
 * BUSINESS, rows 6-10 PREMIUM_ECONOMY, rows 11-30 ECONOMY, columns A-F
 * (180 seats total).
 */
public interface SeatGenerationService {

    List<Seat> generateSeatsForFlight(Flight flight);

}
