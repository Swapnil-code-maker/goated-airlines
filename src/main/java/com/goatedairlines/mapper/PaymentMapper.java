package com.goatedairlines.mapper;

import com.goatedairlines.enums.PaymentMethod;
import com.goatedairlines.enums.PaymentStatus;
import com.goatedairlines.model.Payment;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static Payment map(ResultSet resultSet) throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(resultSet.getInt("payment_id"));
        payment.setBookingId(resultSet.getInt("booking_id"));

        payment.setAmount(resultSet.getBigDecimal("amount"));

        payment.setPaymentMethod(
                PaymentMethod.valueOf(resultSet.getString("payment_method"))
        );

        payment.setPaymentStatus(
                PaymentStatus.valueOf(resultSet.getString("payment_status"))
        );

        payment.setTransactionReference(
                resultSet.getString("transaction_reference")
        );

        payment.setPaymentTime(
                resultSet.getTimestamp("payment_time").toLocalDateTime()
        );

        return payment;
    }
}