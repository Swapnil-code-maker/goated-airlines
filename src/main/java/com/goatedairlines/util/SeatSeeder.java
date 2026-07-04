package com.goatedairlines.util;

import com.goatedairlines.enums.SeatClass;
import com.goatedairlines.enums.SeatStatus;
import com.goatedairlines.model.Flight;
import com.goatedairlines.model.Seat;
import com.goatedairlines.repository.impl.FlightRepositoryImpl;
import com.goatedairlines.repository.impl.SeatRepositoryImpl;
import com.goatedairlines.repository.interfaces.FlightRepository;
import com.goatedairlines.repository.interfaces.SeatRepository;
import com.goatedairlines.service.impl.FlightServiceImpl;
import com.goatedairlines.service.impl.SeatServiceImpl;
import com.goatedairlines.service.interfaces.FlightService;
import com.goatedairlines.service.interfaces.SeatService;

import java.math.BigDecimal;
import java.util.List;

public class SeatSeeder {

    private final FlightService flightService;
    private final SeatService seatService;

    public SeatSeeder() {

        FlightRepository flightRepository =
                new FlightRepositoryImpl();

        SeatRepository seatRepository =
                new SeatRepositoryImpl();

        this.flightService =
                new FlightServiceImpl(flightRepository);

        this.seatService =
                new SeatServiceImpl(seatRepository);
    }

    public static void main(String[] args) {

        System.out.println();
        System.out.println("===============================================");
        System.out.println("        GOATED AIRLINES SEAT SEEDER");
        System.out.println("===============================================");

        new SeatSeeder().seedSeats();

    }

    private void seedSeats() {

        List<Flight> flights = flightService.getAllFlights();

        if (flights.isEmpty()) {

            System.out.println("No flights found.");
            return;

        }

        int totalSeatsGenerated = 0;

        for (Flight flight : flights) {

            System.out.println();
            System.out.println("-----------------------------------------------");
            System.out.println("Flight : " + flight.getFlightNumber());
            System.out.println("-----------------------------------------------");

            totalSeatsGenerated += generateSeats(flight);

        }

        System.out.println();
        System.out.println("===============================================");
        System.out.println("Flights Processed : " + flights.size());
        System.out.println("Seats Generated   : " + totalSeatsGenerated);
        System.out.println("===============================================");

        printCompletionMessage();
    }

    private int generateSeats(Flight flight) {

        int generated = 0;
        // ============================================
        // FIRST CLASS
        // Row 1 (6 Seats)
        // ============================================

        generated += generateSeatRange(
                flight,
                1,
                1,
                SeatClass.FIRST_CLASS,
                new BigDecimal("2.00")
        );

        // ============================================
        // BUSINESS CLASS
        // Rows 2-5 (24 Seats)
        // ============================================

        generated += generateSeatRange(
                flight,
                2,
                5,
                SeatClass.BUSINESS,
                new BigDecimal("1.50")
        );

        // ============================================
        // PREMIUM ECONOMY
        // Rows 6-10 (30 Seats)
        // ============================================

        generated += generateSeatRange(
                flight,
                6,
                10,
                SeatClass.PREMIUM_ECONOMY,
                new BigDecimal("1.25")
        );

        // ============================================
        // ECONOMY
        // Rows 11-30 (120 Seats)
        // ============================================

        generated += generateSeatRange(
                flight,
                11,
                30,
                SeatClass.ECONOMY,
                new BigDecimal("1.00")
        );

        System.out.println("✓ " + generated + " seats generated.");

        printFlightSummary(flight);

        return generated;

    }

    private int generateSeatRange(
            Flight flight,
            int startRow,
            int endRow,
            SeatClass seatClass,
            BigDecimal multiplier) {

        int count = 0;

        char[] columns = {'A', 'B', 'C', 'D', 'E', 'F'};

        for (int row = startRow; row <= endRow; row++) {

            for (char column : columns) {

                String seatNumber = row + String.valueOf(column);

                if (seatService.seatExists(
                        flight.getFlightId(),
                        seatNumber
                )) {
                    continue;
                }

                Seat seat = new Seat();

                seat.setFlightId(flight.getFlightId());
                seat.setSeatNumber(seatNumber);
                seat.setSeatClass(seatClass);
                seat.setSeatStatus(SeatStatus.AVAILABLE);
                seat.setPriceMultiplier(multiplier);

                seatService.saveSeat(seat);

                count++;

            }

        }

        return count;
    }

    /**
     * Prints a summary for a flight.
     */
    private void printFlightSummary(Flight flight) {

        List<Seat> seats =
                seatService.getSeatsByFlight(flight.getFlightId());

        long firstClassSeats = seats.stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.FIRST_CLASS)
                .count();

        long businessSeats = seats.stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.BUSINESS)
                .count();

        long premiumSeats = seats.stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.PREMIUM_ECONOMY)
                .count();

        long economySeats = seats.stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.ECONOMY)
                .count();

        System.out.println("-----------------------------------------------");
        System.out.println("Flight Number : " + flight.getFlightNumber());
        System.out.println("First Class   : " + firstClassSeats);
        System.out.println("Business      : " + businessSeats);
        System.out.println("Premium Eco   : " + premiumSeats);
        System.out.println("Economy       : " + economySeats);
        System.out.println("Total Seats   : " + seats.size());
        System.out.println("-----------------------------------------------");
    }

    /**
     * Prints overall completion message.
     */
    private void printCompletionMessage() {

        System.out.println();
        System.out.println("===============================================");
        System.out.println(" Seat Generation Completed Successfully");
        System.out.println("===============================================");
        System.out.println();
    }
}