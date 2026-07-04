package com.goatedairlines.model;

import com.goatedairlines.enums.Gender;
import com.goatedairlines.enums.PassengerType;

import java.util.Objects;

public class BookingPassenger {

    private Integer bookingPassengerId;
    private Integer bookingId;
    private Integer seatId;

    private String passengerName;
    private Integer age;

    private Gender gender;
    private PassengerType passengerType;

    public BookingPassenger() {
    }

    public BookingPassenger(Integer bookingPassengerId,
                            Integer bookingId,
                            Integer seatId,
                            String passengerName,
                            Integer age,
                            Gender gender,
                            PassengerType passengerType) {

        this.bookingPassengerId = bookingPassengerId;
        this.bookingId = bookingId;
        this.seatId = seatId;
        this.passengerName = passengerName;
        this.age = age;
        this.gender = gender;
        this.passengerType = passengerType;
    }

    public Integer getBookingPassengerId() {
        return bookingPassengerId;
    }

    public void setBookingPassengerId(Integer bookingPassengerId) {
        this.bookingPassengerId = bookingPassengerId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getSeatId() {
        return seatId;
    }

    public void setSeatId(Integer seatId) {
        this.seatId = seatId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public PassengerType getPassengerType() {
        return passengerType;
    }

    public void setPassengerType(PassengerType passengerType) {
        this.passengerType = passengerType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingPassenger that)) return false;
        return Objects.equals(bookingPassengerId, that.bookingPassengerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingPassengerId);
    }

    @Override
    public String toString() {
        return "BookingPassenger{" +
                "bookingPassengerId=" + bookingPassengerId +
                ", bookingId=" + bookingId +
                ", seatId=" + seatId +
                ", passengerName='" + passengerName + '\'' +
                ", age=" + age +
                ", gender=" + gender +
                ", passengerType=" + passengerType +
                '}';
    }
}