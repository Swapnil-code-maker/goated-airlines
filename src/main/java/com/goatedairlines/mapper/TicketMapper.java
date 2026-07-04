package com.goatedairlines.mapper;

import com.goatedairlines.model.Ticket;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class TicketMapper {

    private TicketMapper() {
    }

    public static Ticket map(ResultSet resultSet) throws SQLException {

        Ticket ticket = new Ticket();

        ticket.setTicketId(resultSet.getInt("ticket_id"));
        ticket.setBookingId(resultSet.getInt("booking_id"));

        ticket.setTicketNumber(
                resultSet.getString("ticket_number")
        );

        ticket.setIssueDate(
                resultSet.getTimestamp("issue_date").toLocalDateTime()
        );

        return ticket;
    }
}