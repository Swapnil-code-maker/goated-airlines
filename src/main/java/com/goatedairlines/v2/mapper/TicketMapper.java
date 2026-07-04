package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.entity.BookingPassenger;
import com.goatedairlines.v2.entity.Ticket;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class TicketMapper {

    private final FlightMapper flightMapper;
    private final PassengerMapper passengerMapper;

    /**
     * @param fareAmount the fare to display. v1.0's {@code TicketGenerator}
     *                    preferred the actual stored {@code Payment.amount}
     *                    and only fell back to a freshly computed
     *                    {@code baseFare * priceMultiplier} if no payment
     *                    record existed - callers should pass that same
     *                    precedence in, rather than this mapper
     *                    recomputing it.
     */
    public TicketResponse toResponse(Ticket ticket, BookingPassenger passenger, BigDecimal fareAmount) {
        if (ticket == null) {
            return null;
        }

        var booking = ticket.getBooking();

        return new TicketResponse(
                ticket.getTicketId(),
                ticket.getTicketNumber(),
                booking.getPnr(),
                ticket.getIssueDate(),
                booking.getBookingDate(),
                fareAmount,
                flightMapper.toResponse(booking.getFlight()),
                passengerMapper.toResponse(passenger)
        );
    }

}
