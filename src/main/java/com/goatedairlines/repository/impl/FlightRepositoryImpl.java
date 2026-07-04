package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.FlightMapper;
import com.goatedairlines.model.Flight;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.FlightRepository;

import java.sql.Connection;
import java.time.LocalDate;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightRepositoryImpl extends BaseRepository implements FlightRepository {

    @Override
    public Flight save(Flight flight) {

        String sql = """
                INSERT INTO flights
                (
                    flight_number,
                    departure_airport_id,
                    arrival_airport_id,
                    departure_time,
                    arrival_time,
                    base_fare,
                    flight_status,
                    total_seats,
                    created_at,
                    updated_at
                )
                VALUES
                (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, flight.getFlightNumber());
            preparedStatement.setInt(2, flight.getDepartureAirportId());
            preparedStatement.setInt(3, flight.getArrivalAirportId());
            preparedStatement.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            preparedStatement.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            preparedStatement.setBigDecimal(6, flight.getBaseFare());
            preparedStatement.setString(7, flight.getFlightStatus().name());
            preparedStatement.setInt(8, flight.getTotalSeats());
            preparedStatement.setTimestamp(9, Timestamp.valueOf(flight.getCreatedAt()));
            preparedStatement.setTimestamp(10, Timestamp.valueOf(flight.getUpdatedAt()));

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save flight.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    flight.setFlightId(generatedKeys.getInt(1));
                }

            }

            return flight;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving flight.", exception);
        }
    }

    @Override
    public Optional<Flight> findById(Integer flightId) {

        String sql = """
                SELECT *
                FROM flights
                WHERE flight_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, flightId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(FlightMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching flight by ID.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<Flight> findAll() {

        List<Flight> flights = new ArrayList<>();

        String sql = """
                SELECT *
                FROM flights
                ORDER BY departure_time
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                flights.add(FlightMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching flights.", exception);
        }

        return flights;
    }

    @Override
    public Flight update(Flight flight) {

        String sql = """
                UPDATE flights
                SET
                    flight_number = ?,
                    departure_airport_id = ?,
                    arrival_airport_id = ?,
                    departure_time = ?,
                    arrival_time = ?,
                    base_fare = ?,
                    flight_status = ?,
                    total_seats = ?,
                    updated_at = ?
                WHERE flight_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, flight.getFlightNumber());
            preparedStatement.setInt(2, flight.getDepartureAirportId());
            preparedStatement.setInt(3, flight.getArrivalAirportId());
            preparedStatement.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            preparedStatement.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            preparedStatement.setBigDecimal(6, flight.getBaseFare());
            preparedStatement.setString(7, flight.getFlightStatus().name());
            preparedStatement.setInt(8, flight.getTotalSeats());
            preparedStatement.setTimestamp(9, Timestamp.valueOf(flight.getUpdatedAt()));
            preparedStatement.setInt(10, flight.getFlightId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Flight not found with ID: " + flight.getFlightId());
            }

            return flight;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating flight.", exception);
        }
    }

    @Override
    public boolean delete(Integer flightId) {

        String sql = """
                DELETE FROM flights
                WHERE flight_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, flightId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting flight.", exception);
        }
    }
    @Override
    public List<Flight> searchFlights(
            Integer departureAirportId,
            Integer arrivalAirportId,
            LocalDate departureDate) {

        List<Flight> flights = new ArrayList<>();

        String sql = """
            SELECT *
            FROM flights
            WHERE departure_airport_id = ?
              AND arrival_airport_id = ?
              AND DATE(departure_time) = ?
              AND flight_status = 'SCHEDULED'
            ORDER BY departure_time
            """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, departureAirportId);
            preparedStatement.setInt(2, arrivalAirportId);
            preparedStatement.setDate(3, java.sql.Date.valueOf(departureDate));

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    flights.add(FlightMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error searching flights.", exception);
        }

        return flights;
    }
}