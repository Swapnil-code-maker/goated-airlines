package com.goatedairlines.v2.dto.response;

import com.goatedairlines.v2.enums.Gender;
import com.goatedairlines.v2.enums.PassengerType;
import com.goatedairlines.v2.enums.SeatClass;

/**
 * Passenger + seat details, nested inside {@link BookingResponse} and
 * {@link TicketResponse}.
 */
public record PassengerResponse(

        String passengerName,
        Integer age,
        Gender gender,
        PassengerType passengerType,
        String seatNumber,
        SeatClass seatClass

) {
}
