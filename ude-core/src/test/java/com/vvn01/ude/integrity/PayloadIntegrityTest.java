package com.vvn01.ude.integrity;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PayloadIntegrityTest {
    @Test
    void defensivelyCopiesDigestOnInputAndOutput() {
        byte[] input = new byte[32];
        input[0] = 7;
        PayloadIntegrity value = new PayloadIntegrity("SHA-256", input, "canonical-v1", Instant.EPOCH);
        input[0] = 9;
        byte[] exposed = value.digest();
        exposed[0] = 11;
        assertEquals(7, value.digest()[0]);
    }

    @Test
    void rejectsDigestLengthMismatch() {
        assertThrows(IllegalArgumentException.class, () ->
                new PayloadIntegrity("SHA-256", new byte[48], "canonical-v1", Instant.EPOCH));
    }
}
