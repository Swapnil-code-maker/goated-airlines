package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.BookingPassengerMapper;
import com.goatedairlines.model.BookingPassenger;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.BookingPassengerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingPassengerRepositoryImpl extends BaseRepository implements BookingPassengerRepository {

    @Override
    public BookingPassenger save(BookingPassenger passenger) {

        String sql = """
                INSERT INTO booking_passengers
                (
                    booking_id,
                    seat_id,
                    passenger_name,
                    age,
                    gender,
                    passenger_type
                )
                VALUES
                (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, passenger.getBookingId());
            preparedStatement.setInt(2, passenger.getSeatId());
            preparedStatement.setString(3, passenger.getPassengerName());
            preparedStatement.setInt(4, passenger.getAge());
            preparedStatement.setString(5, passenger.getGender().name());
            preparedStatement.setString(6, passenger.getPassengerType().name());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save booking passenger.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    passenger.setBookingPassengerId(generatedKeys.getInt(1));
                }

            }

            return passenger;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving booking passenger.", exception);
        }
    }

    @Override
    public Optional<BookingPassenger> findById(Integer bookingPassengerId) {

        String sql = """
                SELECT *
                FROM booking_passengers
                WHERE booking_passenger_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingPassengerId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(BookingPassengerMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching booking passenger.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<BookingPassenger> findAll() {

        List<BookingPassenger> passengers = new ArrayList<>();

        String sql = """
                SELECT *
                FROM booking_passengers
                ORDER BY booking_passenger_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                passengers.add(BookingPassengerMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching booking passengers.", exception);
        }

        return passengers;
    }

    @Override
    public List<BookingPassenger> findByBookingId(Integer bookingId) {

        List<BookingPassenger> passengers = new ArrayList<>();

        String sql = """
                SELECT *
                FROM booking_passengers
                WHERE booking_id = ?
                ORDER BY booking_passenger_id
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    passengers.add(BookingPassengerMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching passengers by booking.", exception);
        }

        return passengers;
    }

    @Override
    public BookingPassenger update(BookingPassenger passenger) {

        String sql = """
                UPDATE booking_passengers
                SET
                    booking_id = ?,
                    seat_id = ?,
                    passenger_name = ?,
                    age = ?,
                    gender = ?,
                    passenger_type = ?
                WHERE booking_passenger_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, passenger.getBookingId());
            preparedStatement.setInt(2, passenger.getSeatId());
            preparedStatement.setString(3, passenger.getPassengerName());
            preparedStatement.setInt(4, passenger.getAge());
            preparedStatement.setString(5, passenger.getGender().name());
            preparedStatement.setString(6, passenger.getPassengerType().name());
            preparedStatement.setInt(7, passenger.getBookingPassengerId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Booking passenger not found.");
            }

            return passenger;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating booking passenger.", exception);
        }
    }

    @Override
    public boolean delete(Integer bookingPassengerId) {

        String sql = """
                DELETE FROM booking_passengers
                WHERE booking_passenger_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingPassengerId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting booking passenger.", exception);
        }
    }
}