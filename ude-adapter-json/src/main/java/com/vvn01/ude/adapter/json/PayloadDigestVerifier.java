package com.vvn01.ude.adapter.json;

import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.port.CanonicalizationPort;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * Recomputes a payload digest from caller-supplied bytes.
 * This class does not fetch payloads or provide a canonicalization algorithm.
 */
public final class PayloadDigestVerifier {

    /**
     * Canonicalizes with an explicitly selected, versioned profile and then
     * verifies the resulting bytes against the envelope digest metadata.
     */
    public boolean verifyPayload(byte[] payloadBytes,
                                 PayloadIntegrity expected,
                                 CanonicalizationPort canonicalizer) {
        Objects.requireNonNull(payloadBytes, "payloadBytes");
        Objects.requireNonNull(expected, "expected");
        Objects.requireNonNull(canonicalizer, "canonicalizer");
        if (payloadBytes.length == 0) {
            throw new IllegalArgumentException(
                    "UDE-INTEGRITY-001: Payload bytes must not be empty");
        }
        String selectedProfile = canonicalizer.profileId();
        if (selectedProfile == null
                || !expected.canonicalizationProfile().equals(selectedProfile)) {
            throw new IllegalArgumentException(
                    "UDE-INTEGRITY-003: Canonicalization profile mismatch");
        }
        byte[] canonicalBytes = canonicalizer.canonicalize(payloadBytes.clone());
        if (canonicalBytes == null || canonicalBytes.length == 0) {
            throw new IllegalArgumentException(
                    "UDE-INTEGRITY-004: Canonicalizer returned no canonical bytes");
        }
        return verifyCanonicalBytes(canonicalBytes, expected);
    }

    /**
     * Verifies bytes already canonicalized according to the profile declared
     * by {@code expected}. The caller is responsible for that assertion.
     */
    public boolean verifyCanonicalBytes(byte[] canonicalPayloadBytes,
                                        PayloadIntegrity expected) {
        Objects.requireNonNull(canonicalPayloadBytes, "canonicalPayloadBytes");
        Objects.requireNonNull(expected, "expected");
        if (canonicalPayloadBytes.length == 0) {
            throw new IllegalArgumentException(
                    "UDE-INTEGRITY-001: Canonical payload bytes must not be empty");
        }
        final byte[] actual;
        try {
            actual = MessageDigest.getInstance(expected.algorithm())
                    .digest(canonicalPayloadBytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "UDE-INTEGRITY-002: Required digest algorithm is unavailable", ex);
        }
        return MessageDigest.isEqual(actual, expected.digest());
    }
}
