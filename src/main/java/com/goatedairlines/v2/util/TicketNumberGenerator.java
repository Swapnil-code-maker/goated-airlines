package com.goatedairlines.v2.util;

import java.util.UUID;

/**
 * Ported from v1.0's {@code TicketGenerator} (where ticket number generation
 * was inlined rather than factored out): {@code "TKT" + } the first 10
 * uppercase hex characters of a random UUID.
 */
public final class TicketNumberGenerator {

    private static final String PREFIX = "TKT";
    private static final int LENGTH = 10;

    private TicketNumberGenerator() {
    }

    public static String generate() {
        return PREFIX + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, LENGTH)
                .toUpperCase();
    }

}
