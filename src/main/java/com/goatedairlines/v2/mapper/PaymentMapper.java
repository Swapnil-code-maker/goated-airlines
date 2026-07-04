package com.goatedairlines.v2.mapper;

import com.goatedairlines.v2.dto.response.PaymentResponse;
import com.goatedairlines.v2.dto.response.TicketResponse;
import com.goatedairlines.v2.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment, TicketResponse ticket) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getBooking().getBookingId(),
                payment.getBooking().getPnr(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionReference(),
                payment.getPaymentTime(),
                ticket
        );
    }

}
