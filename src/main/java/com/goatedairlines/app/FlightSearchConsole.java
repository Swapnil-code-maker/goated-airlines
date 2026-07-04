package com.goatedairlines.app;

import com.goatedairlines.model.Airport;
import com.goatedairlines.model.Booking;
import com.goatedairlines.model.BookingPassenger;
import com.goatedairlines.model.Flight;
import com.goatedairlines.model.Seat;
import com.goatedairlines.model.User;
import com.goatedairlines.service.interfaces.AirportService;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.service.interfaces.FlightService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.service.interfaces.SeatService;
import com.goatedairlines.service.interfaces.TicketService;
import com.goatedairlines.util.ConsoleInput;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class FlightSearchConsole {

    private final User loggedInUser;

    private final AirportService airportService;
    private final FlightService flightService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final TicketService ticketService;

    private final Scanner scanner;

    public FlightSearchConsole(
            User loggedInUser,
            AirportService airportService,
            FlightService flightService,
            SeatService seatService,
            BookingService bookingService,
            PaymentService paymentService,
            TicketService ticketService
    ) {

        this.loggedInUser = loggedInUser;
        this.airportService = airportService;
        this.flightService = flightService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.ticketService = ticketService;

        this.scanner = ConsoleInput.getScanner();
    }

    public void start() {

        while (true) {

            System.out.println();
            System.out.println("========================================");
            System.out.println("           SEARCH FLIGHTS");
            System.out.println("========================================");

            List<Airport> airports =
                    airportService.getAllAirports();

            if (airports.isEmpty()) {

                System.out.println("No airports available.");
                return;
            }

            System.out.println();
            System.out.println("Available Airports");
            System.out.println("----------------------------------------");

            for (Airport airport : airports) {

                System.out.printf(
                        "%-3d %-6s %-22s %-20s%n",
                        airport.getAirportId(),
                        airport.getAirportCode(),
                        airport.getAirportName(),
                        airport.getCity()
                );

            }

            System.out.println("----------------------------------------");

            try {

                System.out.print("Departure Airport ID : ");

                Integer departureAirportId =
                        Integer.parseInt(
                                scanner.nextLine()
                        );

                System.out.print("Arrival Airport ID : ");

                Integer arrivalAirportId =
                        Integer.parseInt(
                                scanner.nextLine()
                        );

                if (departureAirportId.equals(arrivalAirportId)) {

                    System.out.println();
                    System.out.println(
                            "Departure and Arrival airport cannot be same."
                    );

                    continue;
                }

                System.out.print(
                        "Journey Date (dd-MM-yyyy) : "
                );

                LocalDate departureDate =
                        LocalDate.parse(
                                scanner.nextLine(),
                                DateTimeFormatter.ofPattern(
                                        "dd-MM-yyyy"
                                )
                        );

                List<Flight> flights =
                        flightService.searchFlights(
                                departureAirportId,
                                arrivalAirportId,
                                departureDate
                        );

                if (flights.isEmpty()) {

                    System.out.println();
                    System.out.println(
                            "No flights available."
                    );

                    continue;
                }

                System.out.println();
                System.out.println(
                        "============== AVAILABLE FLIGHTS =============="
                );

                System.out.printf(
                        "%-5s %-10s %-22s %-22s %-12s %-8s%n",
                        "No",
                        "Flight",
                        "Departure",
                        "Arrival",
                        "Fare",
                        "Seats"
                );

                System.out.println(
                        "--------------------------------------------------------------------------"
                );

                int serial = 1;
                for (Flight flight : flights) {

                    System.out.printf(
                            "%-5d %-10s %-22s %-22s ₹%-11s %-8d%n",
                            serial++,
                            flight.getFlightNumber(),
                            flight.getDepartureTime(),
                            flight.getArrivalTime(),
                            flight.getBaseFare(),
                            flight.getTotalSeats()
                    );

                }

                System.out.println(
                        "--------------------------------------------------------------------------"
                );

                System.out.println();
                System.out.print(
                        "Select Flight (0 = Cancel): "
                );

                int selectedIndex =
                        Integer.parseInt(scanner.nextLine());

                if (selectedIndex == 0) {

                    return;
                }

                if (selectedIndex < 1
                        || selectedIndex > flights.size()) {

                    System.out.println();
                    System.out.println(
                            "Invalid Flight Selection."
                    );

                    continue;
                }

                Flight selectedFlight =
                        flights.get(selectedIndex - 1);

                System.out.println();
                System.out.println(
                        "Selected Flight"
                );

                System.out.println("----------------------------------------");

                System.out.println(
                        "Flight Number : "
                                + selectedFlight.getFlightNumber()
                );

                System.out.println(
                        "Flight ID     : "
                                + selectedFlight.getFlightId()
                );

                System.out.println(
                        "Departure     : "
                                + selectedFlight.getDepartureTime()
                );

                System.out.println(
                        "Arrival       : "
                                + selectedFlight.getArrivalTime()
                );

                System.out.println(
                        "Base Fare     : ₹"
                                + selectedFlight.getBaseFare()
                );

                System.out.println("----------------------------------------");

                SeatSelectionConsole
                        seatSelectionConsole =
                        new SeatSelectionConsole(
                                selectedFlight,
                                seatService
                        );

                Seat selectedSeat =
                        seatSelectionConsole.start();

                if (selectedSeat == null) {
                    return;
                }

                PassengerConsole passengerConsole =
                        new PassengerConsole(selectedSeat);

                BookingPassenger passenger =
                        passengerConsole.start();

                if (passenger == null) {
                    return;
                }

                completeBooking(
                        selectedFlight,
                        selectedSeat,
                        passenger
                );

                return;

            }
            catch (NumberFormatException exception) {

                System.out.println();
                System.out.println(
                        "Please enter valid numeric values."
                );
            }
            catch (DateTimeParseException exception) {

                System.out.println();
                System.out.println(
                        "Invalid date format. Please use dd-MM-yyyy."
                );

            }
            catch (IllegalArgumentException exception) {

                System.out.println();
                System.out.println(
                        exception.getMessage()
                );

            }
            catch (Exception exception) {

                System.out.println();
                System.out.println(
                        "Unable to search flights."
                );

                System.out.println(
                        exception.getMessage()
                );

            }

            System.out.println();
            System.out.println("----------------------------------------");
            System.out.println("1. Search Again");
            System.out.println("2. Back to Dashboard");
            System.out.println("----------------------------------------");
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine();

            if ("2".equals(choice)) {
                return;
            }

        }
    }

    private void completeBooking(
            Flight selectedFlight,
            Seat selectedSeat,
            BookingPassenger passenger
    ) {

        try {

            Booking booking = new Booking();
            booking.setUserId(loggedInUser.getUserId());
            booking.setFlightId(selectedFlight.getFlightId());

            Booking savedBooking =
                    bookingService.createBooking(
                            booking,
                            passenger
                    );

            System.out.println();
            System.out.println("========================================");
            System.out.println("     BOOKING CREATED (PENDING PAYMENT)");
            System.out.println("========================================");
            System.out.println("PNR : " + savedBooking.getPnr());

            BigDecimal fare =
                    selectedFlight.getBaseFare()
                            .multiply(
                                    selectedSeat.getPriceMultiplier()
                            );

            PaymentConsole paymentConsole =
                    new PaymentConsole(
                            savedBooking,
                            fare,
                            bookingService,
                            paymentService
                    );

            boolean paymentSuccessful =
                    paymentConsole.start();

            if (!paymentSuccessful) {

                System.out.println();
                System.out.println(
                        "Booking was not completed."
                );

                return;
            }

            TicketGenerator ticketGenerator =
                    new TicketGenerator(
                            savedBooking,
                            selectedFlight,
                            selectedSeat,
                            passenger,
                            airportService,
                            ticketService,
                            paymentService
                    );

            ticketGenerator.generate();

        } catch (IllegalArgumentException exception) {

            System.out.println();
            System.out.println(
                    exception.getMessage()
            );

        } catch (Exception exception) {

            System.out.println();
            System.out.println(
                    "Unable to complete booking."
            );

            System.out.println(
                    exception.getMessage()
            );

        }

    }

}