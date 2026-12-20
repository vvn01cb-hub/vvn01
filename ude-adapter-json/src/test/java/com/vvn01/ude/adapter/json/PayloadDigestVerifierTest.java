package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.integrity.PayloadIntegrity;
import java.security.MessageDigest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PayloadDigestVerifierTest {
    private final PayloadDigestVerifier verifier = new PayloadDigestVerifier();

    private PayloadIntegrity integrity(String algorithm, byte[] payload) throws Exception {
        byte[] digest = MessageDigest.getInstance(algorithm).digest(payload);
        return new PayloadIntegrity(algorithm, digest, "CANONICAL_JSON_V1", Instant.EPOCH);
    }

    @Test
    void acceptsMatchingSha256Digest() throws Exception {
        byte[] payload = "{\"amount\":100}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(verifier.verifyCanonicalBytes(payload, integrity("SHA-256", payload)));
    }

    @Test
    void rejectsDigestMismatch() throws Exception {
        byte[] expectedPayload = "trusted".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] suppliedPayload = "tampered".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(verifier.verifyCanonicalBytes(
                suppliedPayload, integrity("SHA-256", expectedPayload)));
    }

    @Test
    void supportsSha384AndSha512() throws Exception {
        byte[] payload = "payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(verifier.verifyCanonicalBytes(payload, integrity("SHA-384", payload)));
        assertTrue(verifier.verifyCanonicalBytes(payload, integrity("SHA-512", payload)));
    }

    @Test
    void rejectsEmptyCanonicalBytes() throws Exception {
        byte[] payload = "payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class,
                () -> verifier.verifyCanonicalBytes(new byte[0], integrity("SHA-256", payload)));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> verifier.verifyCanonicalBytes(null, null));
    }
}
