package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.entity.Booking;
import com.goatedairlines.v2.entity.BookingPassenger;

/**
 * Port of v1.0's {@code TicketService} + the generation logic that lived in
 * {@code TicketGenerator.generate()}/{@code generateUniqueTicketNumber()}.
 */
public interface TicketService {

    /**
     * Generates a unique ticket number and issues the ticket for a
     * successfully paid booking. Called by {@code PaymentService} - not
     * exposed directly on any controller. Mirrors
     * {@code TicketServiceImpl.saveTicket}'s "one ticket per booking" guard.
     */
    TicketResponse issueTicket(Booking booking, BookingPassenger passenger);

    /**
     * {@code GET /api/tickets/{pnr}}. Ownership is enforced the same way as
     * {@code BookingService} - see its Javadoc for why.
     */
    TicketResponse getTicketByPnr(Long requestingUserId, String pnr);

}
