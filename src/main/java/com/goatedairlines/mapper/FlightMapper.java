package com.goatedairlines.mapper;

import com.goatedairlines.enums.FlightStatus;
import com.goatedairlines.model.Flight;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class FlightMapper {

    private FlightMapper() {
    }

    public static Flight map(ResultSet resultSet) throws SQLException {

        Flight flight = new Flight();

        flight.setFlightId(resultSet.getInt("flight_id"));
        flight.setFlightNumber(resultSet.getString("flight_number"));

        flight.setDepartureAirportId(resultSet.getInt("departure_airport_id"));
        flight.setArrivalAirportId(resultSet.getInt("arrival_airport_id"));

        flight.setDepartureTime(resultSet.getTimestamp("departure_time").toLocalDateTime());
        flight.setArrivalTime(resultSet.getTimestamp("arrival_time").toLocalDateTime());

        flight.setBaseFare(resultSet.getBigDecimal("base_fare"));

        flight.setFlightStatus(
                FlightStatus.valueOf(resultSet.getString("flight_status"))
        );

        flight.setTotalSeats(resultSet.getInt("total_seats"));

        flight.setCreatedAt(
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );

        flight.setUpdatedAt(
                resultSet.getTimestamp("updated_at").toLocalDateTime()
        );

        return flight;
    }
}