package com.goatedairlines.mapper;

import com.goatedairlines.enums.Gender;
import com.goatedairlines.enums.PassengerType;
import com.goatedairlines.model.BookingPassenger;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class BookingPassengerMapper {

    private BookingPassengerMapper() {
    }

    public static BookingPassenger map(ResultSet resultSet) throws SQLException {

        BookingPassenger passenger = new BookingPassenger();

        passenger.setBookingPassengerId(resultSet.getInt("booking_passenger_id"));
        passenger.setBookingId(resultSet.getInt("booking_id"));
        passenger.setSeatId(resultSet.getInt("seat_id"));

        passenger.setPassengerName(resultSet.getString("passenger_name"));
        passenger.setAge(resultSet.getInt("age"));

        passenger.setGender(
                Gender.valueOf(resultSet.getString("gender"))
        );

        passenger.setPassengerType(
                PassengerType.valueOf(resultSet.getString("passenger_type"))
        );

        return passenger;
    }
}