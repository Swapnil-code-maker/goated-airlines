package com.goatedairlines.app;

import com.goatedairlines.model.User;
import com.goatedairlines.service.interfaces.AirportService;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.service.interfaces.FlightService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.service.interfaces.SeatService;
import com.goatedairlines.service.interfaces.TicketService;
import com.goatedairlines.util.ConsoleInput;

import java.util.Scanner;

public class UserDashboard {

    private final User loggedInUser;
    private final AirportService airportService;
    private final FlightService flightService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final TicketService ticketService;
    private final Scanner scanner;

    public UserDashboard(User loggedInUser,
                         AirportService airportService,
                         FlightService flightService,
                         SeatService seatService,
                         BookingService bookingService,
                         PaymentService paymentService,
                         TicketService ticketService) {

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
            System.out.println("         GOATED AIRLINES");
            System.out.println("========================================");
            System.out.println("Welcome, " + loggedInUser.getFullName());
            System.out.println("----------------------------------------");
            System.out.println("1. Search Flights");
            System.out.println("2. My Bookings");
            System.out.println("3. My Profile");
            System.out.println("4. Logout");
            System.out.println("5. Exit");
            System.out.println("----------------------------------------");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" -> searchFlights();

                case "2" -> myBookings();

                case "3" -> myProfile();

                case "4" -> {
                    System.out.println("\nLogging out...");
                    return;
                }

                case "5" -> {
                    System.out.println("\nThank you for choosing Goated Airlines!");
                    System.exit(0);
                }

                default -> System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private void searchFlights() {

        FlightSearchConsole flightSearchConsole =
                new FlightSearchConsole(
                        loggedInUser,
                        airportService,
                        flightService,
                        seatService,
                        bookingService,
                        paymentService,
                        ticketService
                );

        flightSearchConsole.start();
    }

    private void myBookings() {
        System.out.println("\n🚧 Booking Module Coming Soon...");
    }

    private void myProfile() {

        System.out.println("\n========== MY PROFILE ==========");

        System.out.println("User ID      : " + loggedInUser.getUserId());
        System.out.println("Full Name    : " + loggedInUser.getFullName());
        System.out.println("Email        : " + loggedInUser.getEmail());
        System.out.println("Phone Number : " + loggedInUser.getPhoneNumber());
        System.out.println("Role         : " + loggedInUser.getRole());
        System.out.println("Status       : " + loggedInUser.getStatus());
    }
}