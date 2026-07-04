package com.goatedairlines.repository.impl;

import com.goatedairlines.mapper.PaymentMapper;
import com.goatedairlines.model.Payment;
import com.goatedairlines.repository.BaseRepository;
import com.goatedairlines.repository.interfaces.PaymentRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentRepositoryImpl extends BaseRepository implements PaymentRepository {

    @Override
    public Payment save(Payment payment) {

        String sql = """
                INSERT INTO payments
                (
                    booking_id,
                    amount,
                    payment_method,
                    payment_status,
                    transaction_reference,
                    payment_time
                )
                VALUES
                (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, payment.getBookingId());
            preparedStatement.setBigDecimal(2, payment.getAmount());
            preparedStatement.setString(3, payment.getPaymentMethod().name());
            preparedStatement.setString(4, payment.getPaymentStatus().name());
            preparedStatement.setString(5, payment.getTransactionReference());
            preparedStatement.setTimestamp(6, Timestamp.valueOf(payment.getPaymentTime()));

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Failed to save payment.");
            }

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    payment.setPaymentId(generatedKeys.getInt(1));
                }

            }

            return payment;

        } catch (SQLException exception) {
            throw new RuntimeException("Error saving payment.", exception);
        }
    }

    @Override
    public Optional<Payment> findById(Integer paymentId) {

        String sql = """
                SELECT *
                FROM payments
                WHERE payment_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, paymentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(PaymentMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching payment.", exception);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Payment> findByBookingId(Integer bookingId) {

        String sql = """
                SELECT *
                FROM payments
                WHERE booking_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, bookingId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(PaymentMapper.map(resultSet));
                }

            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching payment by booking ID.", exception);
        }

        return Optional.empty();
    }

    @Override
    public List<Payment> findAll() {

        List<Payment> payments = new ArrayList<>();

        String sql = """
                SELECT *
                FROM payments
                ORDER BY payment_time DESC
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                payments.add(PaymentMapper.map(resultSet));
            }

        } catch (SQLException exception) {
            throw new RuntimeException("Error fetching payments.", exception);
        }

        return payments;
    }

    @Override
    public Payment update(Payment payment) {

        String sql = """
                UPDATE payments
                SET
                    booking_id = ?,
                    amount = ?,
                    payment_method = ?,
                    payment_status = ?,
                    transaction_reference = ?,
                    payment_time = ?
                WHERE payment_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, payment.getBookingId());
            preparedStatement.setBigDecimal(2, payment.getAmount());
            preparedStatement.setString(3, payment.getPaymentMethod().name());
            preparedStatement.setString(4, payment.getPaymentStatus().name());
            preparedStatement.setString(5, payment.getTransactionReference());
            preparedStatement.setTimestamp(6, Timestamp.valueOf(payment.getPaymentTime()));
            preparedStatement.setInt(7, payment.getPaymentId());

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected == 0) {
                throw new RuntimeException("Payment not found.");
            }

            return payment;

        } catch (SQLException exception) {
            throw new RuntimeException("Error updating payment.", exception);
        }
    }

    @Override
    public boolean delete(Integer paymentId) {

        String sql = """
                DELETE FROM payments
                WHERE payment_id = ?
                """;

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, paymentId);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new RuntimeException("Error deleting payment.", exception);
        }
    }
}