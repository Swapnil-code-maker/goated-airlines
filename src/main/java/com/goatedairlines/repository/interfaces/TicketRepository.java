package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    Ticket save(Ticket ticket);

    Optional<Ticket> findById(Integer ticketId);

    Optional<Ticket> findByBookingId(Integer bookingId);

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    List<Ticket> findAll();

    Ticket update(Ticket ticket);

    boolean delete(Integer ticketId);
}