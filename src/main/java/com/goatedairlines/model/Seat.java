package com.goatedairlines.model;

import com.goatedairlines.enums.SeatClass;
import com.goatedairlines.enums.SeatStatus;

import java.math.BigDecimal;
import java.util.Objects;

public class Seat {

    private Integer seatId;
    private Integer flightId;

    private String seatNumber;

    private SeatClass seatClass;

    private SeatStatus seatStatus;

    private BigDecimal priceMultiplier;

    public Seat() {
    }

    public Seat(Integer seatId,
                Integer flightId,
                String seatNumber,
                SeatClass seatClass,
                SeatStatus seatStatus,
                BigDecimal priceMultiplier) {

        this.seatId = seatId;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.seatStatus = seatStatus;
        this.priceMultiplier = priceMultiplier;
    }

    public Integer getSeatId() {
        return seatId;
    }

    public void setSeatId(Integer seatId) {
        this.seatId = seatId;
    }

    public Integer getFlightId() {
        return flightId;
    }

    public void setFlightId(Integer flightId) {
        this.flightId = flightId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(SeatClass seatClass) {
        this.seatClass = seatClass;
    }

    public SeatStatus getSeatStatus() {
        return seatStatus;
    }

    public void setSeatStatus(SeatStatus seatStatus) {
        this.seatStatus = seatStatus;
    }

    public BigDecimal getPriceMultiplier() {
        return priceMultiplier;
    }

    public void setPriceMultiplier(BigDecimal priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Seat seat)) {
            return false;
        }

        return Objects.equals(seatId, seat.seatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId);
    }

    @Override
    public String toString() {

        return "Seat{" +
                "seatId=" + seatId +
                ", flightId=" + flightId +
                ", seatNumber='" + seatNumber + '\'' +
                ", seatClass=" + seatClass +
                ", seatStatus=" + seatStatus +
                ", priceMultiplier=" + priceMultiplier +
                '}';
    }
}