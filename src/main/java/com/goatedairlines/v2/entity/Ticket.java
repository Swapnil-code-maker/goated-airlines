package com.goatedairlines.v2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * The e-ticket issued once a booking's payment succeeds. Maps 1:1 onto
 * v1.0's {@code Ticket} model and the {@code tickets} table. Like
 * {@code payments.booking_id}, {@code tickets.booking_id} is UNIQUE, so this
 * is modeled as a {@link OneToOne} association: at most one ticket per
 * booking, matching v1.0's {@code TicketServiceImpl.saveTicket} guard.
 */
@Entity
@Table(name = "tickets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "ticketId")
@ToString(exclude = "booking")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ticket_id")
    private Long ticketId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "ticket_number", nullable = false, length = 20, unique = true)
    private String ticketNumber;

    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

}
