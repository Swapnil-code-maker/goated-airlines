package com.goatedairlines.v2.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PnrGeneratorTest {

    @Test
    void generatesTenCharacterAlphanumericCode() {
        String pnr = PnrGenerator.generate();
        assertThat(pnr).hasSize(10);
        assertThat(pnr).matches("^[A-Z0-9]{10}$");
    }

    @Test
    void generatesDistinctCodesAcrossManyCalls() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            seen.add(PnrGenerator.generate());
        }
        // Collisions are possible in theory but should be exceedingly rare
        // across 1000 draws from a 36^10 keyspace.
        assertThat(seen).hasSize(1000);
    }

}
