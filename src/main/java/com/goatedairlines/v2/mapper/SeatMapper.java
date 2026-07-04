package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.SeatResponse;
import com.goatedairlines.v2.entity.Seat;
import com.goatedairlines.v2.util.FareCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SeatMapper {

    /**
     * finalFare = flight.baseFare * seat.priceMultiplier, exactly as v1.0's
     * FlightSearchConsole computed it before displaying a seat to the user.
     */
    public SeatResponse toResponse(Seat seat) {
        if (seat == null) {
            return null;
        }
        BigDecimal finalFare = FareCalculator.calculate(seat.getFlight().getBaseFare(), seat.getPriceMultiplier());

        return new SeatResponse(
                seat.getSeatId(),
                seat.getFlight().getFlightId(),
                seat.getSeatNumber(),
                seat.getSeatClass(),
                seat.getSeatStatus(),
                seat.getPriceMultiplier(),
                finalFare
        );
    }

}
