package com.goatedairlines.v2.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The one fare formula in the whole system: {@code baseFare * priceMultiplier},
 * rounded to 2 decimal places. Ported from v1.0, where this exact
 * multiplication was inlined independently in {@code FlightSearchConsole}
 * and {@code TicketGenerator}. Factored into one place here so it's
 * computed identically everywhere (seat listings, booking creation,
 * payment amount, ticket display).
 */
public final class FareCalculator {

    private FareCalculator() {
    }

    public static BigDecimal calculate(BigDecimal baseFare, BigDecimal priceMultiplier) {
        return baseFare.multiply(priceMultiplier).setScale(2, RoundingMode.HALF_UP);
    }

}
