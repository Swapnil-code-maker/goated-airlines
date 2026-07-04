package com.goatedairlines.v2.util;

import java.security.SecureRandom;

/**
 * Ported from v1.0's {@code com.goatedairlines.util.PnrGenerator}: a
 * 10-character alphanumeric (A-Z, 0-9) code.
 *
 * <p><b>Minor hardening over v1.0:</b> v1.0 used {@link java.util.Random}.
 * PNRs are looked up via an authenticated endpoint in v2.0
 * ({@code GET /api/bookings/pnr/{pnr}}), but since they function as
 * lookup identifiers, generating them with {@link SecureRandom} instead
 * costs nothing and removes any theoretical predictability concern.</p>
 */
public final class PnrGenerator {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PnrGenerator() {
    }

    public static String generate() {
        StringBuilder builder = new StringBuilder(LENGTH);
        for (int index = 0; index < LENGTH; index++) {
            builder.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return builder.toString();
    }

}
