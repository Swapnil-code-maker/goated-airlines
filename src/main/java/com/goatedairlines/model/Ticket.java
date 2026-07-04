package com.goatedairlines.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Ticket {

    private Integer ticketId;
    private Integer bookingId;
    private String ticketNumber;
    private LocalDateTime issueDate;

    public Ticket() {
    }

    public Ticket(Integer ticketId,
                  Integer bookingId,
                  String ticketNumber,
                  LocalDateTime issueDate) {

        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.ticketNumber = ticketNumber;
        this.issueDate = issueDate;
    }

    public Integer getTicketId() {
        return ticketId;
    }

    public void setTicketId(Integer ticketId) {
        this.ticketId = ticketId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof Ticket ticket)) return false;
        return Objects.equals(ticketId, ticket.ticketId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", bookingId=" + bookingId +
                ", ticketNumber='" + ticketNumber + '\'' +
                ", issueDate=" + issueDate +
                '}';
    }
}