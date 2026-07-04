package com.goatedairlines.service.interfaces;

import com.goatedairlines.model.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketService {

    /**
     * Validates and saves a new ticket.
     */
    Ticket saveTicket(Ticket ticket);

    /**
     * Find ticket by ID.
     */
    Optional<Ticket> getTicketById(Integer ticketId);

    /**
     * Find ticket issued for a booking.
     */
    Optional<Ticket> getTicketByBookingId(Integer bookingId);

    /**
     * Find ticket by ticket number.
     */
    Optional<Ticket> getTicketByTicketNumber(String ticketNumber);

    /**
     * Returns all tickets.
     */
    List<Ticket> getAllTickets();

    /**
     * Update ticket.
     */
    Ticket updateTicket(Ticket ticket);

    /**
     * Delete ticket.
     */
    boolean deleteTicket(Integer ticketId);

}
