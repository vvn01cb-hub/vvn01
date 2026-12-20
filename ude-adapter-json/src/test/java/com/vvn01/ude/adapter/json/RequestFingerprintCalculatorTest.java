package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.port.CanonicalizationPort;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.junit.jupiter.api.Test;

class RequestFingerprintCalculatorTest {
    private final RequestFingerprintCalculator calculator = new RequestFingerprintCalculator();

    private CanonicalizationPort identity(String profile) {
        return new CanonicalizationPort() {
            @Override public String profileId() { return profile; }
            @Override public byte[] canonicalize(byte[] bytes) { return bytes; }
        };
    }

    @Test
    void calculatesStableSha256FingerprintForCanonicalRequest() throws Exception {
        byte[] request = "{\"exchangeId\":\"ex-1\",\"consumer\":\"consumer-1\"}"
                .getBytes(StandardCharsets.UTF_8);
        var fingerprint = calculator.calculate(request, "UDE_HANDOFF_REQUEST_V1",
                identity("UDE_HANDOFF_REQUEST_V1"));
        String expected = java.util.HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(request));
        assertEquals("SHA-256", fingerprint.algorithm());
        assertEquals(expected, fingerprint.digestHex());
    }

    @Test
    void sameCanonicalRequestProducesSameFingerprint() {
        byte[] request = "canonical-request".getBytes(StandardCharsets.UTF_8);
        var first = calculator.calculate(request, "UDE_HANDOFF_REQUEST_V1",
                identity("UDE_HANDOFF_REQUEST_V1"));
        var second = calculator.calculate(request.clone(), "UDE_HANDOFF_REQUEST_V1",
                identity("UDE_HANDOFF_REQUEST_V1"));
        assertEquals(first, second);
    }

    @Test
    void rejectsDifferentCanonicalizationProfile() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(
                new byte[]{1}, "UDE_HANDOFF_REQUEST_V1", identity("OTHER_PROFILE")));
    }

    @Test
    void rejectsEmptyRequestBytes() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(
                new byte[0], "UDE_HANDOFF_REQUEST_V1", identity("UDE_HANDOFF_REQUEST_V1")));
    }

    @Test
    void rejectsCanonicalizerReturningEmptyBytes() {
        CanonicalizationPort empty = new CanonicalizationPort() {
            @Override public String profileId() { return "UDE_HANDOFF_REQUEST_V1"; }
            @Override public byte[] canonicalize(byte[] bytes) { return new byte[0]; }
        };
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(
                new byte[]{1}, "UDE_HANDOFF_REQUEST_V1", empty));
    }
}
