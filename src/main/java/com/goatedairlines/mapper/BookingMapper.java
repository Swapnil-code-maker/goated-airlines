package com.goatedairlines.mapper;

import com.goatedairlines.enums.BookingStatus;
import com.goatedairlines.model.Booking;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static Booking map(ResultSet resultSet) throws SQLException {

        Booking booking = new Booking();

        booking.setBookingId(resultSet.getInt("booking_id"));
        booking.setPnr(resultSet.getString("pnr"));

        booking.setUserId(resultSet.getInt("user_id"));
        booking.setFlightId(resultSet.getInt("flight_id"));

        booking.setBookingStatus(
                BookingStatus.valueOf(
                        resultSet.getString("booking_status")
                )
        );

        booking.setBookingDate(
                resultSet.getTimestamp("booking_date").toLocalDateTime()
        );

        int waitlistPosition = resultSet.getInt("waitlist_position");

        if (!resultSet.wasNull()) {
            booking.setWaitlistPosition(waitlistPosition);
        }

        return booking;
    }

}
