package com.goatedairlines.v2.validator;

import com.goatedairlines.v2.dto.request.CreatePaymentRequest;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Per-payment-method format validation, ported verbatim from v1.0's
 * {@code PaymentConsole.collectAndValidatePaymentDetails}: UPI
 * {@code ^[\w.\-]+@[\w]+$}; card number 16 digits; expiry {@code MM/YY};
 * CVV 3 digits; net banking limited to 4 recognized banks.
 *
 * <p>Extracted out of {@code PaymentServiceImpl} into its own component so
 * these format rules are independently unit-testable without standing up
 * the rest of the payment/booking orchestration.</p>
 */
@Component
public class PaymentDetailValidator {

    private static final Set<String> VALID_BANK_CODES = Set.of("SBI", "HDFC", "ICICI", "AXIS");

    public boolean isValid(CreatePaymentRequest request) {
        return switch (request.paymentMethod()) {
            case UPI -> isValidUpi(request.upiId());
            case CREDIT_CARD, DEBIT_CARD -> isValidCard(request.cardNumber(), request.cardExpiry(), request.cardCvv());
            case NET_BANKING -> isValidBankCode(request.bankCode());
        };
    }

    public boolean isValidUpi(String upiId) {
        return upiId != null && upiId.matches("^[\\w.\\-]+@[\\w]+$");
    }

    public boolean isValidCard(String cardNumber, String expiry, String cvv) {
        return cardNumber != null && cardNumber.matches("^\\d{16}$")
                && expiry != null && expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")
                && cvv != null && cvv.matches("^\\d{3}$");
    }

    public boolean isValidBankCode(String bankCode) {
        return bankCode != null && VALID_BANK_CODES.contains(bankCode.toUpperCase());
    }

}
