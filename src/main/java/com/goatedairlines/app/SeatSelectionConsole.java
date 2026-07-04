package com.goatedairlines.app;

import com.goatedairlines.enums.SeatStatus;
import com.goatedairlines.model.Flight;
import com.goatedairlines.model.Seat;
import com.goatedairlines.service.interfaces.SeatService;
import com.goatedairlines.util.ConsoleInput;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class SeatSelectionConsole {

    private final Flight flight;
    private final SeatService seatService;
    private final Scanner scanner;

    public SeatSelectionConsole(
            Flight flight,
            SeatService seatService
    ) {

        this.flight = flight;
        this.seatService = seatService;
        this.scanner = ConsoleInput.getScanner();

    }

    public Seat start() {

        while (true) {

            System.out.println();
            System.out.println("==============================================");
            System.out.println("              SEAT SELECTION");
            System.out.println("==============================================");

            List<Seat> seats =
                    seatService.getSeatsByFlight(
                            flight.getFlightId()
                    );

            if (seats.isEmpty()) {

                System.out.println("No seats available for this flight.");
                return null;

            }

            System.out.printf(
                    "%-5s %-10s %-12s %-12s %-12s%n",
                    "No",
                    "Seat",
                    "Class",
                    "Status",
                    "Fare"
            );

            System.out.println("--------------------------------------------------------------");

            int serial = 1;

            for (Seat seat : seats) {

                BigDecimal finalFare =
                        flight.getBaseFare()
                                .multiply(
                                        seat.getPriceMultiplier()
                                );

                System.out.printf(
                        "%-5d %-10s %-12s %-12s ₹%-12s%n",
                        serial++,
                        seat.getSeatNumber(),
                        seat.getSeatClass(),
                        seat.getSeatStatus(),
                        finalFare
                );

            }

            System.out.println("--------------------------------------------------------------");

            System.out.println();
            System.out.print("Select Seat (0 = Cancel): ");
            int selectedIndex =
                    Integer.parseInt(
                            scanner.nextLine()
                    );

            if (selectedIndex == 0) {

                return null;

            }

            if (selectedIndex < 1
                    || selectedIndex > seats.size()) {

                System.out.println();
                System.out.println(
                        "Invalid seat selection."
                );

                continue;

            }

            Seat selectedSeat =
                    seats.get(selectedIndex - 1);

            if (selectedSeat.getSeatStatus()
                    != SeatStatus.AVAILABLE) {

                System.out.println();
                System.out.println(
                        "Selected seat is not available."
                );

                continue;

            }

            BigDecimal finalFare =
                    flight.getBaseFare()
                            .multiply(
                                    selectedSeat.getPriceMultiplier()
                            );

            System.out.println();
            System.out.println("==============================================");
            System.out.println("            SELECTED SEAT DETAILS");
            System.out.println("==============================================");

            System.out.println(
                    "Flight Number : "
                            + flight.getFlightNumber()
            );

            System.out.println(
                    "Seat Number   : "
                            + selectedSeat.getSeatNumber()
            );

            System.out.println(
                    "Seat Class    : "
                            + selectedSeat.getSeatClass()
            );

            System.out.println(
                    "Seat Status   : "
                            + selectedSeat.getSeatStatus()
            );

            System.out.println(
                    "Base Fare     : ₹"
                            + flight.getBaseFare()
            );

            System.out.println(
                    "Final Fare    : ₹"
                            + finalFare
            );

            System.out.println("----------------------------------------------");
            System.out.println("1. Confirm Seat");
            System.out.println("2. Choose Another Seat");
            System.out.println("----------------------------------------------");
            System.out.print("Enter your choice : ");

            String choice =
                    scanner.nextLine();
            if ("1".equals(choice)) {

                System.out.println();
                System.out.println("==============================================");
                System.out.println("Seat Confirmed Successfully!");
                System.out.println("==============================================");

                return selectedSeat;

            }

            if ("2".equals(choice)) {

                continue;

            }

            System.out.println();
            System.out.println("Invalid choice. Please try again.");

        }

    }
}