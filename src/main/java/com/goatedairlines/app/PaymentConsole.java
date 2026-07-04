package com.goatedairlines.app;

import com.goatedairlines.enums.PaymentMethod;
import com.goatedairlines.enums.PaymentStatus;
import com.goatedairlines.model.Booking;
import com.goatedairlines.model.Payment;
import com.goatedairlines.service.interfaces.BookingService;
import com.goatedairlines.service.interfaces.PaymentService;
import com.goatedairlines.util.ConsoleInput;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

public class PaymentConsole {

    private static final int MAX_ATTEMPTS = 3;

    private final Booking booking;
    private final BigDecimal amount;

    private final BookingService bookingService;
    private final PaymentService paymentService;

    private final Scanner scanner;

    public PaymentConsole(
            Booking booking,
            BigDecimal amount,
            BookingService bookingService,
            PaymentService paymentService
    ) {

        this.booking = booking;
        this.amount = amount;
        this.bookingService = bookingService;
        this.paymentService = paymentService;

        this.scanner = ConsoleInput.getScanner();
    }

    /**
     * Runs the payment simulation.
     *
     * @return true if payment succeeded and the booking was confirmed,
     *         false if the booking was cancelled (by choice or after
     *         exhausting all payment attempts).
     */
    public boolean start() {

        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {

            System.out.println();
            System.out.println("========================================");
            System.out.println("               PAYMENT");
            System.out.println("========================================");
            System.out.println("PNR          : " + booking.getPnr());
            System.out.println("Amount Due   : ₹" + amount);
            System.out.println("----------------------------------------");
            System.out.println("1. UPI");
            System.out.println("2. Credit Card");
            System.out.println("3. Debit Card");
            System.out.println("4. Net Banking");
            System.out.println("5. Cancel Booking");
            System.out.println("----------------------------------------");
            System.out.print("Select Payment Method : ");

            String choice = scanner.nextLine();

            PaymentMethod method;

            switch (choice) {

                case "1" -> method = PaymentMethod.UPI;

                case "2" -> method = PaymentMethod.CREDIT_CARD;

                case "3" -> method = PaymentMethod.DEBIT_CARD;

                case "4" -> method = PaymentMethod.NET_BANKING;

                case "5" -> {

                    cancelAndRelease();
                    return false;

                }

                default -> {

                    System.out.println();
                    System.out.println(
                            "Invalid choice. Please try again."
                    );

                    method = null;

                }

            }

            if (method == null) {
                continue;
            }

            boolean paymentDetailsValid =
                    collectAndValidatePaymentDetails(method);

            attempts++;

            PaymentStatus status =
                    paymentDetailsValid
                            ? PaymentStatus.SUCCESS
                            : PaymentStatus.FAILED;

            Payment payment =
                    savePaymentAttempt(method, status);

            if (status == PaymentStatus.SUCCESS) {

                bookingService.confirmBooking(
                        booking.getBookingId()
                );

                System.out.println();
                System.out.println("========================================");
                System.out.println("          PAYMENT SUCCESSFUL");
                System.out.println("========================================");
                System.out.println(
                        "Transaction Ref : "
                                + payment.getTransactionReference()
                );
                System.out.println("========================================");

                return true;
            }

            System.out.println();
            System.out.println(
                    "Payment Failed. The details entered were invalid."
            );

            if (attempts >= MAX_ATTEMPTS) {

                System.out.println();
                System.out.println(
                        "Maximum payment attempts reached."
                );

                cancelAndRelease();

                return false;
            }

            System.out.println(
                    "Attempts remaining : "
                            + (MAX_ATTEMPTS - attempts)
            );

        }

        return false;

    }

    private boolean collectAndValidatePaymentDetails(
            PaymentMethod method
    ) {

        switch (method) {

            case UPI -> {

                System.out.print(
                        "Enter UPI ID (e.g. name@bank) : "
                );

                String upiId =
                        scanner.nextLine().trim();

                return upiId.matches(
                        "^[\\w.\\-]+@[\\w]+$"
                );

            }

            case CREDIT_CARD, DEBIT_CARD -> {

                System.out.print(
                        "Card Number (16 digits) : "
                );

                String cardNumber =
                        scanner.nextLine().trim();

                System.out.print(
                        "Expiry (MM/YY) : "
                );

                String expiry =
                        scanner.nextLine().trim();

                System.out.print(
                        "CVV (3 digits) : "
                );

                String cvv =
                        scanner.nextLine().trim();

                return cardNumber.matches("^\\d{16}$")
                        && expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")
                        && cvv.matches("^\\d{3}$");

            }

            case NET_BANKING -> {

                System.out.println();
                System.out.println("Select Bank");
                System.out.println("1. State Bank of India");
                System.out.println("2. HDFC Bank");
                System.out.println("3. ICICI Bank");
                System.out.println("4. Axis Bank");
                System.out.print("Choice : ");

                String bankChoice =
                        scanner.nextLine().trim();

                return bankChoice.equals("1")
                        || bankChoice.equals("2")
                        || bankChoice.equals("3")
                        || bankChoice.equals("4");

            }

            default -> {
                return false;
            }

        }

    }

    /**
     * payments.booking_id is UNIQUE, so a booking can only ever have
     * one payment row. The first attempt inserts it; any retry after
     * a failure updates that same row rather than inserting a new one.
     */
    private Payment savePaymentAttempt(
            PaymentMethod method,
            PaymentStatus status
    ) {

        Optional<Payment> existingPayment =
                paymentService.getPaymentByBookingId(
                        booking.getBookingId()
                );

        Payment payment =
                existingPayment.orElseGet(Payment::new);

        payment.setBookingId(booking.getBookingId());
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(status);
        payment.setTransactionReference(generateTransactionReference());
        payment.setPaymentTime(LocalDateTime.now());

        if (existingPayment.isPresent()) {
            return paymentService.updatePayment(payment);
        }

        return paymentService.savePayment(payment);

    }

    private String generateTransactionReference() {

        return "TXN"
                + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase();

    }

    private void cancelAndRelease() {

        bookingService.cancelBooking(
                booking.getBookingId()
        );

        System.out.println();
        System.out.println("========================================");
        System.out.println("   Booking Cancelled. Seat Released.");
        System.out.println("========================================");

    }

}
