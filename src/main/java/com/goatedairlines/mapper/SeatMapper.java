package com.goatedairlines.mapper;

import com.goatedairlines.enums.SeatClass;
import com.goatedairlines.enums.SeatStatus;
import com.goatedairlines.model.Seat;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class SeatMapper {

    private SeatMapper() {
    }

    public static Seat map(ResultSet resultSet) throws SQLException {

        Seat seat = new Seat();

        seat.setSeatId(resultSet.getInt("seat_id"));
        seat.setFlightId(resultSet.getInt("flight_id"));

        seat.setSeatNumber(resultSet.getString("seat_number"));

        seat.setSeatClass(
                SeatClass.valueOf(
                        resultSet.getString("seat_class")
                )
        );

        seat.setSeatStatus(
                SeatStatus.valueOf(
                        resultSet.getString("seat_status")
                )
        );

        seat.setPriceMultiplier(
                resultSet.getBigDecimal("price_multiplier")
        );

        return seat;
    }
}