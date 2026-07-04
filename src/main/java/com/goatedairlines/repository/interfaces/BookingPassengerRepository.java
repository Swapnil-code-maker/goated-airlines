package com.goatedairlines.repository.interfaces;

import com.goatedairlines.model.BookingPassenger;

import java.util.List;
import java.util.Optional;

public interface BookingPassengerRepository {

    BookingPassenger save(BookingPassenger passenger);

    Optional<BookingPassenger> findById(Integer bookingPassengerId);

    List<BookingPassenger> findAll();

    List<BookingPassenger> findByBookingId(Integer bookingId);

    BookingPassenger update(BookingPassenger passenger);

    boolean delete(Integer bookingPassengerId);
}