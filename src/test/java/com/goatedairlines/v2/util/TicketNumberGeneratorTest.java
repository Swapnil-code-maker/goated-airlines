package com.goatedairlines.v2.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TicketNumberGeneratorTest {

    @Test
    void generatesTicketNumberWithTktPrefix() {
        String ticketNumber = TicketNumberGenerator.generate();
        assertThat(ticketNumber).startsWith("TKT");
        assertThat(ticketNumber).hasSize(13); // "TKT" + 10 chars
        assertThat(ticketNumber).matches("^TKT[A-F0-9]{10}$");
    }

}
