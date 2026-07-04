package com.goatedairlines.service.impl;

import com.goatedairlines.model.Ticket;
import com.goatedairlines.repository.interfaces.TicketRepository;
import com.goatedairlines.service.interfaces.TicketService;

import java.util.List;
import java.util.Optional;

public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;

    public TicketServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public Ticket saveTicket(Ticket ticket) {

        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }

        if (ticket.getBookingId() == null) {
            throw new IllegalArgumentException("Booking ID is required.");
        }

        if (ticket.getTicketNumber() == null
                || ticket.getTicketNumber().isBlank()) {
            throw new IllegalArgumentException("Ticket number is required.");
        }

        if (ticketRepository.findByBookingId(ticket.getBookingId()).isPresent()) {
            throw new IllegalArgumentException(
                    "A ticket has already been issued for this booking."
            );
        }

        return ticketRepository.save(ticket);
    }

    @Override
    public Optional<Ticket> getTicketById(Integer ticketId) {

        if (ticketId == null || ticketId <= 0) {
            throw new IllegalArgumentException("Invalid ticket ID.");
        }

        return ticketRepository.findById(ticketId);
    }

    @Override
    public Optional<Ticket> getTicketByBookingId(Integer bookingId) {

        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException("Invalid booking ID.");
        }

        return ticketRepository.findByBookingId(bookingId);
    }

    @Override
    public Optional<Ticket> getTicketByTicketNumber(String ticketNumber) {

        if (ticketNumber == null || ticketNumber.isBlank()) {
            throw new IllegalArgumentException("Ticket number cannot be empty.");
        }

        return ticketRepository.findByTicketNumber(ticketNumber);
    }

    @Override
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Override
    public Ticket updateTicket(Ticket ticket) {

        if (ticket == null || ticket.getTicketId() == null) {
            throw new IllegalArgumentException("Invalid ticket.");
        }

        return ticketRepository.update(ticket);
    }

    @Override
    public boolean deleteTicket(Integer ticketId) {

        if (ticketId == null || ticketId <= 0) {
            throw new IllegalArgumentException("Invalid ticket ID.");
        }

        return ticketRepository.delete(ticketId);
    }

}
