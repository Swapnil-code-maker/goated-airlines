package com.goatedairlines.util;

import java.util.Scanner;

/**
 * Every console class previously created its own {@code new Scanner(System.in)}.
 * When stdin is a single continuous stream (which it always is, whether piped
 * or an interactive terminal), each new Scanner instance performs its own
 * buffered read directly against System.in and can silently consume lines
 * that a later Scanner instance would otherwise need - the first Scanner to
 * read never "gives back" what it buffered internally. Chaining several
 * console classes together (Authentication -> Dashboard -> FlightSearch ->
 * SeatSelection -> Passenger -> Payment) turns this into a real bug: input
 * meant for one prompt gets silently swallowed by a different class's
 * Scanner, desynchronizing every prompt after it.
 * <p>
 * The fix is a single Scanner instance shared by reference across the
 * entire console layer for the lifetime of the application.
 */
public final class ConsoleInput {

    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }

    public static Scanner getScanner() {
        return SCANNER;
    }

}
