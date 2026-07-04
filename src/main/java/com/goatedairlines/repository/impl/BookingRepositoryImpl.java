package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.BookingMapper;
import com.goatedairlines.model.Booking;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.BookingRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingRepositoryImpl extends BaseRepository implements BookingRepository {

    @Override
    public Booking save(Booking booking) {

        String sql = """
                INSERT INTO bookings
                (
                    pnr,
                    user_id,
                    flight_id,
                    booking_status,
                    booking_date,
                    waitlist_position
                )
                VALUES
                (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(
                             sql,
                             PreparedStatement.RETURN_GENERATED_KEYS
                     )) {

            preparedStatement.setString(1, booking.getPnr());
            preparedStatement.setInt(2, booking.getUserId());
            preparedStatement.setInt(3, booking.getFlightId());

            preparedStatement.setString(
                    4,
                    booking.getBookingStatus().name()
            );

            preparedStatement.setTimestamp(
                    5,
                    Timestamp.valueOf(booking.getBookingDate())
            );

            if (booking.getWaitlistPosition() == null) {

                preparedStatement.setNull(
                        6,
                        java.sql.Types.INTEGER
                );

            } else {

                preparedStatement.setInt(
                        6,
                        booking.getWaitlistPosition()
                );

            }

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save booking.");
            }

            try (ResultSet generatedKeys =
                         preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    booking.setBookingId(
                            generatedKeys.getInt(1)
                    );
                }

            }

            return booking;

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error saving booking.",
                    exception
            );

        }

    }
    @Override
    public Optional<Booking> findById(Integer bookingId) {

        String sql = """
                SELECT *
                FROM bookings
                WHERE booking_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingId);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            BookingMapper.map(resultSet)
                    );
                }

            }

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error fetching booking by ID.",
                    exception
            );

        }

        return Optional.empty();
    }

    @Override
    public Optional<Booking> findByPnr(String pnr) {

        String sql = """
                SELECT *
                FROM bookings
                WHERE pnr = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, pnr);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(
                            BookingMapper.map(resultSet)
                    );
                }

            }

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error fetching booking by PNR.",
                    exception
            );

        }

        return Optional.empty();
    }
    @Override
    public List<Booking> findAll() {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
                SELECT *
                FROM bookings
                ORDER BY booking_date DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                bookings.add(
                        BookingMapper.map(resultSet)
                );
            }

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error fetching bookings.",
                    exception
            );

        }

        return bookings;
    }

    @Override
    public List<Booking> findByUserId(Integer userId) {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
                SELECT *
                FROM bookings
                WHERE user_id = ?
                ORDER BY booking_date DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    bookings.add(
                            BookingMapper.map(resultSet)
                    );

                }

            }

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error fetching user bookings.",
                    exception
            );

        }

        return bookings;
    }

    @Override
    public List<Booking> findByFlightId(Integer flightId) {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
                SELECT *
                FROM bookings
                WHERE flight_id = ?
                ORDER BY booking_date
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, flightId);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    bookings.add(
                            BookingMapper.map(resultSet)
                    );

                }

            }

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error fetching flight bookings.",
                    exception
            );

        }

        return bookings;
    }
    @Override
    public Booking update(Booking booking) {

        String sql = """
                UPDATE bookings
                SET
                    pnr = ?,
                    user_id = ?,
                    flight_id = ?,
                    booking_status = ?,
                    booking_date = ?,
                    waitlist_position = ?
                WHERE booking_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, booking.getPnr());
            preparedStatement.setInt(2, booking.getUserId());
            preparedStatement.setInt(3, booking.getFlightId());

            preparedStatement.setString(
                    4,
                    booking.getBookingStatus().name()
            );

            preparedStatement.setTimestamp(
                    5,
                    Timestamp.valueOf(booking.getBookingDate())
            );

            if (booking.getWaitlistPosition() == null) {

                preparedStatement.setNull(
                        6,
                        java.sql.Types.INTEGER
                );

            } else {

                preparedStatement.setInt(
                        6,
                        booking.getWaitlistPosition()
                );

            }

            preparedStatement.setInt(
                    7,
                    booking.getBookingId()
            );

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException(
                        "Booking not found with ID: "
                                + booking.getBookingId()
                );
            }

            return booking;

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error updating booking.",
                    exception
            );

        }

    }

    @Override
    public boolean delete(Integer bookingId) {

        String sql = """
                DELETE FROM bookings
                WHERE booking_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {

            throw new RuntimeException(
                    "Error deleting booking.",
                    exception
            );

        }

    }

}
