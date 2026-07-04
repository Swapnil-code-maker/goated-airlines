package com.goatedairlines.app;

import com.goatedairlines.model.Airport;
import com.goatedairlines.model.Booking;
import com.goatedairlines.model.BookingPassenger;
import com.goatedairlines.model.Flight;
import com.goatedairlines.model.Payment;
import com.goatedairlines.model.Seat;
import com.goatedairlines.model.Ticket;
import com.goatedairlines.service.interfaces.AirportService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.service.interfaces.TicketService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class TicketGenerator {

    private final Booking booking;
    private final Flight flight;
    private final Seat seat;
    private final BookingPassenger passenger;

    private final AirportService airportService;
    private final TicketService ticketService;
    private final PaymentService paymentService;

    public TicketGenerator(
            Booking booking,
            Flight flight,
            Seat seat,
            BookingPassenger passenger,
            AirportService airportService,
            TicketService ticketService,
            PaymentService paymentService
    ) {

        this.booking = booking;
        this.flight = flight;
        this.seat = seat;
        this.passenger = passenger;
        this.airportService = airportService;
        this.ticketService = ticketService;
        this.paymentService = paymentService;

    }

    /**
     * Generates and saves the ticket, then prints the boarding pass.
     */
    public Ticket generate() {

        Ticket ticket = new Ticket();
        ticket.setBookingId(booking.getBookingId());
        ticket.setTicketNumber(generateUniqueTicketNumber());
        ticket.setIssueDate(LocalDateTime.now());

        Ticket savedTicket =
                ticketService.saveTicket(ticket);

        printBoardingPass(savedTicket);

        return savedTicket;

    }

    private String generateUniqueTicketNumber() {

        String ticketNumber;
        int attempts = 0;

        do {

            ticketNumber =
                    "TKT"
                            + UUID.randomUUID()
                                    .toString()
                                    .replace("-", "")
                                    .substring(0, 10)
                                    .toUpperCase();

            attempts++;

        } while (ticketService.getTicketByTicketNumber(ticketNumber)
                .isPresent() && attempts < 5);

        return ticketNumber;

    }

    private void printBoardingPass(Ticket ticket) {

        Airport departureAirport =
                airportService.getAirportById(
                        flight.getDepartureAirportId()
                );

        Airport arrivalAirport =
                airportService.getAirportById(
                        flight.getArrivalAirportId()
                );

        BigDecimal farePaid =
                paymentService.getPaymentByBookingId(
                        booking.getBookingId()
                )
                        .map(Payment::getAmount)
                        .orElse(
                                flight.getBaseFare()
                                        .multiply(
                                                seat.getPriceMultiplier()
                                        )
                        );

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd-MM-yyyy HH:mm"
                );

        System.out.println();
        System.out.println("========================================");
        System.out.println("        E-TICKET / BOARDING PASS");
        System.out.println("========================================");
        System.out.println(
                "Ticket No.     : " + ticket.getTicketNumber()
        );
        System.out.println(
                "PNR            : " + booking.getPnr()
        );
        System.out.println("----------------------------------------");
        System.out.println(
                "Passenger      : " + passenger.getPassengerName()
        );
        System.out.println(
                "Age / Gender   : " + passenger.getAge()
                        + " / " + passenger.getGender()
        );
        System.out.println(
                "Passenger Type : " + passenger.getPassengerType()
        );
        System.out.println("----------------------------------------");
        System.out.println(
                "Flight         : " + flight.getFlightNumber()
        );
        System.out.println(
                "From           : " + departureAirport.getAirportName()
                        + " (" + departureAirport.getAirportCode() + ")"
        );
        System.out.println(
                "To             : " + arrivalAirport.getAirportName()
                        + " (" + arrivalAirport.getAirportCode() + ")"
        );
        System.out.println(
                "Departure      : "
                        + flight.getDepartureTime().format(formatter)
        );
        System.out.println(
                "Arrival        : "
                        + flight.getArrivalTime().format(formatter)
        );
        System.out.println("----------------------------------------");
        System.out.println(
                "Seat           : " + seat.getSeatNumber()
                        + " (" + seat.getSeatClass() + ")"
        );
        System.out.println(
                "Fare Paid      : \u20B9" + farePaid
        );
        System.out.println(
                "Booking Time   : "
                        + booking.getBookingDate().format(formatter)
        );
        System.out.println(
                "Issued         : "
                        + ticket.getIssueDate().format(formatter)
        );
        System.out.println("========================================");
        System.out.println("   Thank you for flying Goated Airlines!");
        System.out.println("========================================");

    }

}
