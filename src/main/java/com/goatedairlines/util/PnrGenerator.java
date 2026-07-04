package com.goatedairlines.util;

import java.util.Random;

public final class PnrGenerator {

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final Random RANDOM = new Random();

    private PnrGenerator() {
    }

    public static String generate() {

        StringBuilder builder = new StringBuilder();

        for (int index = 0; index < 10; index++) {

            builder.append(
                    CHARACTERS.charAt(
                            RANDOM.nextInt(CHARACTERS.length())
                    )
            );

        }

        return builder.toString();
    }

}