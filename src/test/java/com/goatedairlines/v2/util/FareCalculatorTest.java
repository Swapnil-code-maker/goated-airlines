package com.goatedairlines.v2.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FareCalculatorTest {

    @Test
    void calculatesEconomyFareAtBaseRate() {
        BigDecimal result = FareCalculator.calculate(new BigDecimal("4999.00"), new BigDecimal("1.00"));
        assertThat(result).isEqualByComparingTo("4999.00");
    }

    @Test
    void calculatesFirstClassFareAtDoubleRate() {
        BigDecimal result = FareCalculator.calculate(new BigDecimal("4999.00"), new BigDecimal("2.00"));
        assertThat(result).isEqualByComparingTo("9998.00");
    }

    @Test
    void roundsToTwoDecimalPlaces() {
        BigDecimal result = FareCalculator.calculate(new BigDecimal("4999.00"), new BigDecimal("1.25"));
        assertThat(result).isEqualByComparingTo("6248.75");
        assertThat(result.scale()).isEqualTo(2);
    }

}
