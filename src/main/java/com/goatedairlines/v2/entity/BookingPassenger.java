package com.goatedairlines.v2.entity;

import com.goatedairlines.v2.enums.Gender;
import com.goatedairlines.v2.enums.PassengerType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * A passenger travelling on a booking, occupying exactly one seat. Maps 1:1
 * onto v1.0's {@code BookingPassenger} model and the
 * {@code booking_passengers} table.
 *
 * <p>v1.0's booking flow only ever creates a single passenger per booking
 * (one seat selected -&gt; one passenger form). v2.0 preserves that exact
 * behavior in {@code POST /api/bookings} rather than introducing
 * multi-passenger bookings, which v1.0 never implemented; the schema (and
 * this entity) can already support it in the future since each row is its
 * own booking/seat pair.</p>
 */
@Entity
@Table(
        name = "booking_passengers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_booking_seat",
                columnNames = {"booking_id", "seat_id"}
        )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "bookingPassengerId")
@ToString(exclude = {"booking", "seat"})
public class BookingPassenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_passenger_id")
    private Long bookingPassengerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 10)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "passenger_type", nullable = false, length = 10)
    @Builder.Default
    private PassengerType passengerType = PassengerType.ADULT;

}
