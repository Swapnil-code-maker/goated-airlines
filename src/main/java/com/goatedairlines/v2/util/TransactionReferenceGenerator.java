package com.goatedairlines.v2.util;

import java.util.UUID;

/**
 * Ported from v1.0's {@code PaymentConsole.generateTransactionReference}
 * (inlined there rather than factored out): {@code "TXN" + } the first 12
 * uppercase hex characters of a random UUID. Generated for both successful
 * and failed payment attempts, matching v1.0 exactly.
 */
public final class TransactionReferenceGenerator {

    private static final String PREFIX = "TXN";
    private static final int LENGTH = 12;

    private TransactionReferenceGenerator() {
    }

    public static String generate() {
        return PREFIX + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, LENGTH)
                .toUpperCase();
    }

}
