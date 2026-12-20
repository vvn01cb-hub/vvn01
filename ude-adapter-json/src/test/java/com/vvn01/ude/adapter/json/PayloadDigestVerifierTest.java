package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.port.CanonicalizationPort;
import java.security.MessageDigest;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PayloadDigestVerifierTest {
    private final PayloadDigestVerifier verifier = new PayloadDigestVerifier();

    private PayloadIntegrity integrity(String algorithm, byte[] payload) throws Exception {
        byte[] digest = MessageDigest.getInstance(algorithm).digest(payload);
        return new PayloadIntegrity(algorithm, digest, "CANONICAL_JSON_V1", Instant.EPOCH);
    }

    private CanonicalizationPort identityCanonicalizer(String profile) {
        return new CanonicalizationPort() {
            @Override public String profileId() { return profile; }
            @Override public byte[] canonicalize(byte[] bytes) { return bytes; }
        };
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
    void verifiesRawPayloadOnlyThroughMatchingCanonicalizationProfile() throws Exception {
        byte[] payload = "payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        PayloadIntegrity metadata = integrity("SHA-256", payload);
        assertTrue(verifier.verifyPayload(
                payload, metadata, identityCanonicalizer("CANONICAL_JSON_V1")));
    }

    @Test
    void rejectsCanonicalizationProfileMismatch() throws Exception {
        byte[] payload = "payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        PayloadIntegrity metadata = integrity("SHA-256", payload);
        assertThrows(IllegalArgumentException.class, () -> verifier.verifyPayload(
                payload, metadata, identityCanonicalizer("CANONICAL_JSON_V2")));
    }

    @Test
    void rejectsCanonicalizerReturningNoBytes() throws Exception {
        byte[] payload = "payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        PayloadIntegrity metadata = integrity("SHA-256", payload);
        CanonicalizationPort empty = new CanonicalizationPort() {
            @Override public String profileId() { return "CANONICAL_JSON_V1"; }
            @Override public byte[] canonicalize(byte[] bytes) { return new byte[0]; }
        };
        assertThrows(IllegalArgumentException.class,
                () -> verifier.verifyPayload(payload, metadata, empty));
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
        assertThrows(NullPointerException.class,
                () -> verifier.verifyPayload(null, null, null));
    }
}
