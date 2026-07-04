package com.goatedairlines.app;

import com.goatedairlines.model.User;
import com.goatedairlines.service.interfaces.AirportService;
import com.goatedairlines.service.interfaces.AuthenticationService;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.service.interfaces.FlightService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.service.interfaces.SeatService;
import com.goatedairlines.service.interfaces.TicketService;
import com.goatedairlines.util.ConsoleInput;

import java.util.Scanner;

public class AuthenticationConsole {

    private final AuthenticationService authenticationService;
    private final AirportService airportService;
    private final FlightService flightService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final TicketService ticketService;
    private final Scanner scanner;

    public AuthenticationConsole(
            AuthenticationService authenticationService,
            AirportService airportService,
            FlightService flightService,
            SeatService seatService,
            BookingService bookingService,
            PaymentService paymentService,
            TicketService ticketService) {

        this.authenticationService = authenticationService;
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
            System.out.println("========== AUTHENTICATION ==========");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" -> register();

                case "2" -> login();

                case "3" -> {
                    System.out.println("\nThank you for using Goated Airlines.");
                    return;
                }

                default -> System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private void register() {

        try {

            User user = new User();

            System.out.print("Full Name: ");
            user.setFullName(scanner.nextLine());

            System.out.print("Email: ");
            user.setEmail(scanner.nextLine());

            System.out.print("Password: ");
            user.setPassword(scanner.nextLine());

            System.out.print("Phone Number: ");
            user.setPhoneNumber(scanner.nextLine());

            authenticationService.register(user);

            System.out.println("\nRegistration Successful!");

        } catch (Exception exception) {

            System.out.println("\nRegistration Failed!");
            System.out.println(exception.getMessage());

        }
    }

    private void login() {

        try {

            System.out.print("Email: ");
            String email = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            User user = authenticationService.login(email, password);

            System.out.println();
            System.out.println("=================================");
            System.out.println("Login Successful!");
            System.out.println("=================================");

            UserDashboard dashboard =
                    new UserDashboard(
                            user,
                            airportService,
                            flightService,
                            seatService,
                            bookingService,
                            paymentService,
                            ticketService
                    );

            dashboard.start();

        } catch (Exception exception) {

            System.out.println();
            System.out.println("Login Failed!");
            System.out.println(exception.getMessage());

        }
    }
}