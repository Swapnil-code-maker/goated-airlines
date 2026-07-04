package com.goatedairlines.v2.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionReferenceGeneratorTest {

    @Test
    void generatesReferenceWithTxnPrefix() {
        String ref = TransactionReferenceGenerator.generate();
        assertThat(ref).startsWith("TXN");
        assertThat(ref).hasSize(15); // "TXN" + 12 chars
        assertThat(ref).matches("^TXN[A-F0-9]{12}$");
    }

}
