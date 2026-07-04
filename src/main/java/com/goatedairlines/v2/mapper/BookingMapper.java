package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.BookingResponse;
import com.goatedairlines.v2.entity.Booking;
import com.goatedairlines.v2.entity.BookingPassenger;
import com.goatedairlines.v2.util.FareCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final FlightMapper flightMapper;
    private final PassengerMapper passengerMapper;

    public BookingResponse toResponse(Booking booking, BookingPassenger passenger) {
        if (booking == null) {
            return null;
        }

        BigDecimal fareAmount = null;
        if (passenger != null && passenger.getSeat() != null) {
            fareAmount = FareCalculator.calculate(booking.getFlight().getBaseFare(), passenger.getSeat().getPriceMultiplier());
        }

        return new BookingResponse(
                booking.getBookingId(),
                booking.getPnr(),
                booking.getBookingStatus(),
                booking.getBookingDate(),
                flightMapper.toResponse(booking.getFlight()),
                passengerMapper.toResponse(passenger),
                fareAmount
        );
    }

}
