package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.SeatMapper;
import com.goatedairlines.model.Seat;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.SeatRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SeatRepositoryImpl extends BaseRepository implements SeatRepository {

    @Override
    public Seat save(Seat seat) {

        String sql = """
                INSERT INTO seats
                (
                    flight_id,
                    seat_number,
                    seat_class,
                    seat_status,
                    price_multiplier
                )
                VALUES
                (?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, seat.getFlightId());
            preparedStatement.setString(2, seat.getSeatNumber());
            preparedStatement.setString(3, seat.getSeatClass().name());
            preparedStatement.setString(4, seat.getSeatStatus().name());
            preparedStatement.setBigDecimal(5, seat.getPriceMultiplier());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save seat.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    seat.setSeatId(generatedKeys.getInt(1));
                }

            }

            return seat;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving seat.", exception);
        }
    }

    @Override
    public Optional<Seat> findById(Integer seatId) {

        String sql = """
                SELECT *
                FROM seats
                WHERE seat_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, seatId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(SeatMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching seat.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<Seat> findAll() {

        List<Seat> seats = new ArrayList<>();

        String sql = """
                SELECT *
                FROM seats
                ORDER BY flight_id, seat_class, seat_number
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                seats.add(SeatMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching seats.", exception);
        }

        return seats;
    }

    @Override
    public Seat update(Seat seat) {

        String sql = """
                UPDATE seats
                SET
                    flight_id = ?,
                    seat_number = ?,
                    seat_class = ?,
                    seat_status = ?,
                    price_multiplier = ?
                WHERE seat_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, seat.getFlightId());
            preparedStatement.setString(2, seat.getSeatNumber());
            preparedStatement.setString(3, seat.getSeatClass().name());
            preparedStatement.setString(4, seat.getSeatStatus().name());
            preparedStatement.setBigDecimal(5, seat.getPriceMultiplier());
            preparedStatement.setInt(6, seat.getSeatId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Seat not found with ID: " + seat.getSeatId());
            }

            return seat;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating seat.", exception);
        }
    }

    @Override
    public boolean delete(Integer seatId) {

        String sql = """
                DELETE FROM seats
                WHERE seat_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, seatId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting seat.", exception);
        }
    }

    @Override
    public List<Seat> findByFlightId(Integer flightId) {

        List<Seat> seats = new ArrayList<>();

        String sql = """
                SELECT *
                FROM seats
                WHERE flight_id = ?
                ORDER BY seat_class, seat_number
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, flightId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    seats.add(SeatMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException(
                    "Error fetching seats for flight.",
                    exception
            );
        }

        return seats;
    }

    @Override
    public Optional<Seat> findByFlightIdAndSeatNumber(
            Integer flightId,
            String seatNumber) {

        String sql = """
                SELECT *
                FROM seats
                WHERE flight_id = ?
                  AND seat_number = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, flightId);
            preparedStatement.setString(2, seatNumber);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(SeatMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException(
                    "Error fetching seat.",
                    exception
            );
        }

        return Optional.empty();
    }
}