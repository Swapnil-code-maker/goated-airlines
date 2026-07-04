package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.TicketMapper;
import com.goatedairlines.model.Ticket;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.TicketRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketRepositoryImpl extends BaseRepository implements TicketRepository {

    @Override
    public Ticket save(Ticket ticket) {

        String sql = """
                INSERT INTO tickets
                (
                    booking_id,
                    ticket_number,
                    issue_date
                )
                VALUES
                (?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, ticket.getBookingId());
            preparedStatement.setString(2, ticket.getTicketNumber());
            preparedStatement.setTimestamp(3, Timestamp.valueOf(ticket.getIssueDate()));

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save ticket.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    ticket.setTicketId(generatedKeys.getInt(1));
                }

            }

            return ticket;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving ticket.", exception);
        }
    }

    @Override
    public Optional<Ticket> findById(Integer ticketId) {

        String sql = """
                SELECT *
                FROM tickets
                WHERE ticket_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, ticketId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(TicketMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching ticket.", exception);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Ticket> findByBookingId(Integer bookingId) {

        String sql = """
                SELECT *
                FROM tickets
                WHERE booking_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(TicketMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching ticket by booking ID.", exception);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Ticket> findByTicketNumber(String ticketNumber) {

        String sql = """
                SELECT *
                FROM tickets
                WHERE ticket_number = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, ticketNumber);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(TicketMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching ticket by ticket number.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<Ticket> findAll() {

        List<Ticket> tickets = new ArrayList<>();

        String sql = """
                SELECT *
                FROM tickets
                ORDER BY issue_date DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                tickets.add(TicketMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching tickets.", exception);
        }

        return tickets;
    }

    @Override
    public Ticket update(Ticket ticket) {

        String sql = """
                UPDATE tickets
                SET
                    booking_id = ?,
                    ticket_number = ?,
                    issue_date = ?
                WHERE ticket_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, ticket.getBookingId());
            preparedStatement.setString(2, ticket.getTicketNumber());
            preparedStatement.setTimestamp(3, Timestamp.valueOf(ticket.getIssueDate()));
            preparedStatement.setInt(4, ticket.getTicketId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Ticket not found.");
            }

            return ticket;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating ticket.", exception);
        }
    }

    @Override
    public boolean delete(Integer ticketId) {

        String sql = """
                DELETE FROM tickets
                WHERE ticket_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, ticketId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting ticket.", exception);
        }
    }
}