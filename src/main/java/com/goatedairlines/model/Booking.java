package com.goatedairlines.model;

import com.goatedairlines.enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {

    private Integer bookingId;

    private String pnr;

    private Integer userId;

    private Integer flightId;

    private BookingStatus bookingStatus;

    private LocalDateTime bookingDate;

    private Integer waitlistPosition;

    public Booking() {
    }

    public Booking(Integer bookingId,
                   String pnr,
                   Integer userId,
                   Integer flightId,
                   BookingStatus bookingStatus,
                   LocalDateTime bookingDate,
                   Integer waitlistPosition) {

        this.bookingId = bookingId;
        this.pnr = pnr;
        this.userId = userId;
        this.flightId = flightId;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
        this.waitlistPosition = waitlistPosition;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getFlightId() {
        return flightId;
    }

    public void setFlightId(Integer flightId) {
        this.flightId = flightId;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public Integer getWaitlistPosition() {
        return waitlistPosition;
    }

    public void setWaitlistPosition(Integer waitlistPosition) {
        this.waitlistPosition = waitlistPosition;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Booking booking)) {
            return false;
        }

        return Objects.equals(bookingId, booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }

    @Override
    public String toString() {

        return "Booking{" +
                "bookingId=" + bookingId +
                ", pnr='" + pnr + '\'' +
                ", userId=" + userId +
                ", flightId=" + flightId +
                ", bookingStatus=" + bookingStatus +
                ", bookingDate=" + bookingDate +
                ", waitlistPosition=" + waitlistPosition +
                '}';
    }
}
