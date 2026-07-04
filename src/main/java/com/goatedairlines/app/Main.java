package com.goatedairlines.app;

import com.goatedairlines.repository.impl.AirportRepositoryImpl;
import com.goatedairlines.repository.impl.BookingPassengerRepositoryImpl;
import com.goatedairlines.repository.impl.BookingRepositoryImpl;
import com.goatedairlines.repository.impl.FlightRepositoryImpl;
import com.goatedairlines.repository.impl.PaymentRepositoryImpl;
import com.goatedairlines.repository.impl.SeatRepositoryImpl;
import com.goatedairlines.repository.impl.TicketRepositoryImpl;
import com.goatedairlines.repository.impl.UserRepositoryImpl;
import com.goatedairlines.repository.interfaces.AirportRepository;
import com.goatedairlines.repository.interfaces.BookingPassengerRepository;
import com.goatedairlines.repository.interfaces.BookingRepository;
import com.goatedairlines.repository.interfaces.FlightRepository;
import com.goatedairlines.repository.interfaces.PaymentRepository;
import com.goatedairlines.repository.interfaces.SeatRepository;
import com.goatedairlines.repository.interfaces.TicketRepository;
import com.goatedairlines.repository.interfaces.UserRepository;
import com.goatedairlines.service.impl.AirportServiceImpl;
import com.goatedairlines.service.impl.AuthenticationServiceImpl;
import com.goatedairlines.service.impl.BookingServiceImpl;
import com.goatedairlines.service.impl.FlightServiceImpl;
import com.goatedairlines.service.impl.PaymentServiceImpl;
import com.goatedairlines.service.impl.SeatServiceImpl;
import com.goatedairlines.service.impl.TicketServiceImpl;
import com.goatedairlines.service.interfaces.AirportService;
import com.goatedairlines.service.interfaces.AuthenticationService;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.service.interfaces.FlightService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.service.interfaces.SeatService;
import com.goatedairlines.service.interfaces.TicketService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) {

        // Ensures ₹ and other non-ASCII characters render correctly
        // regardless of the host OS's default console charset.
        System.setOut(
                new PrintStream(
                        System.out,
                        true,
                        StandardCharsets.UTF_8
                )
        );

        System.out.println("=================================");
        System.out.println("      GOATED AIRLINES");
        System.out.println("   Flight Booking System");
        System.out.println("=================================");

        // ==========================
        // Repositories
        // ==========================

        UserRepository userRepository = new UserRepositoryImpl();
        AirportRepository airportRepository = new AirportRepositoryImpl();
        FlightRepository flightRepository = new FlightRepositoryImpl();
        SeatRepository seatRepository = new SeatRepositoryImpl();
        BookingRepository bookingRepository = new BookingRepositoryImpl();
        BookingPassengerRepository bookingPassengerRepository =
                new BookingPassengerRepositoryImpl();
        PaymentRepository paymentRepository = new PaymentRepositoryImpl();
        TicketRepository ticketRepository = new TicketRepositoryImpl();

        // ==========================
        // Services
        // ==========================

        AuthenticationService authenticationService =
                new AuthenticationServiceImpl(userRepository);

        AirportService airportService =
                new AirportServiceImpl(airportRepository);

        FlightService flightService =
                new FlightServiceImpl(flightRepository);

        SeatService seatService =
                new SeatServiceImpl(seatRepository);

        BookingService bookingService =
                new BookingServiceImpl(
                        bookingRepository,
                        seatRepository,
                        bookingPassengerRepository
                );

        PaymentService paymentService =
                new PaymentServiceImpl(paymentRepository);

        TicketService ticketService =
                new TicketServiceImpl(ticketRepository);

        // ==========================
        // Console
        // ==========================

        AuthenticationConsole authenticationConsole =
                new AuthenticationConsole(
                        authenticationService,
                        airportService,
                        flightService,
                        seatService,
                        bookingService,
                        paymentService,
                        ticketService
                );

        authenticationConsole.start();
    }
}