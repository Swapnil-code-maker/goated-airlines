package com.goatedairlines.v2.validator;

import com.goatedairlines.v2.dto.request.CreatePaymentRequest;
import com.goatedairlines.v2.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the exact per-method format rules ported from v1.0's
 * {@code PaymentConsole.collectAndValidatePaymentDetails}.
 */
class PaymentDetailValidatorTest {

    private final PaymentDetailValidator validator = new PaymentDetailValidator();

    // ---- UPI ----------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"user@upi", "john.doe@paytm", "abc_123@ybl"})
    void acceptsValidUpiIds(String upiId) {
        assertThat(validator.isValidUpi(upiId)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"notanupi", "@upi", "user@", "user with space@upi"})
    void rejectsInvalidUpiIds(String upiId) {
        assertThat(validator.isValidUpi(upiId)).isFalse();
    }

    @Test
    void rejectsNullUpiId() {
        assertThat(validator.isValidUpi(null)).isFalse();
    }

    // ---- Card (CREDIT_CARD / DEBIT_CARD) --------------------------------

    @Test
    void acceptsValidCardDetails() {
        assertThat(validator.isValidCard("1234567812345678", "12/28", "123")).isTrue();
    }

    @Test
    void rejectsCardNumberNot16Digits() {
        assertThat(validator.isValidCard("12345", "12/28", "123")).isFalse();
    }

    @Test
    void rejectsInvalidExpiryMonth() {
        assertThat(validator.isValidCard("1234567812345678", "13/28", "123")).isFalse();
    }

    @Test
    void rejectsExpiryWithoutSlash() {
        assertThat(validator.isValidCard("1234567812345678", "1228", "123")).isFalse();
    }

    @Test
    void rejectsCvvNot3Digits() {
        assertThat(validator.isValidCard("1234567812345678", "12/28", "12345")).isFalse();
    }

    // ---- Net banking -----------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"SBI", "HDFC", "ICICI", "AXIS", "sbi", "hdfc"})
    void acceptsRecognizedBanks(String bankCode) {
        assertThat(validator.isValidBankCode(bankCode)).isTrue();
    }

    @Test
    void rejectsUnrecognizedBank() {
        assertThat(validator.isValidBankCode("SOME_RANDOM_BANK")).isFalse();
    }

    // ---- Full request dispatch -------------------------------------------

    @Test
    void dispatchesToUpiValidationForUpiMethod() {
        CreatePaymentRequest request = new CreatePaymentRequest(
                1L, PaymentMethod.UPI, "user@upi", null, null, null, null
        );
        assertThat(validator.isValid(request)).isTrue();
    }

    @Test
    void dispatchesToCardValidationForCreditCardMethod() {
        CreatePaymentRequest request = new CreatePaymentRequest(
                1L, PaymentMethod.CREDIT_CARD, null, "1234567812345678", "12/28", "123", null
        );
        assertThat(validator.isValid(request)).isTrue();
    }

    @Test
    void dispatchesToBankValidationForNetBankingMethod() {
        CreatePaymentRequest request = new CreatePaymentRequest(
                1L, PaymentMethod.NET_BANKING, null, null, null, null, "HDFC"
        );
        assertThat(validator.isValid(request)).isTrue();
    }

}
