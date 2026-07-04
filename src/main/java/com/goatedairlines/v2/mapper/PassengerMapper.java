package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.PassengerResponse;
import com.goatedairlines.v2.entity.BookingPassenger;
import org.springframework.stereotype.Component;

@Component
public class PassengerMapper {

    public PassengerResponse toResponse(BookingPassenger passenger) {
        if (passenger == null) {
            return null;
        }
        return new PassengerResponse(
                passenger.getPassengerName(),
                passenger.getAge(),
                passenger.getGender(),
                passenger.getPassengerType(),
                passenger.getSeat().getSeatNumber(),
                passenger.getSeat().getSeatClass()
        );
    }

}
