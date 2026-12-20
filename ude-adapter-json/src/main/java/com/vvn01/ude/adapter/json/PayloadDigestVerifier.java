package com.vvn01.ude.adapter.json;

import com.vvn01.ude.integrity.PayloadIntegrity;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * Recomputes a payload digest from caller-supplied canonical bytes.
 *
 * The caller MUST canonicalize the payload according to
 * {@link PayloadIntegrity#canonicalizationProfile()} before calling this class.
 * This verifier does not fetch payloads or implement canonicalization.
 */
public final class PayloadDigestVerifier {

    /**
     * @param canonicalPayloadBytes payload bytes already canonicalized using the
     *                              profile declared by {@code expected}
     * @param expected              trusted envelope digest metadata
     * @return true only when the recomputed digest matches the declared digest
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
            // PayloadIntegrity restricts algorithms to standard SHA-2 names.
            throw new IllegalStateException(
                    "UDE-INTEGRITY-002: Required digest algorithm is unavailable", ex);
        }
        return MessageDigest.isEqual(actual, expected.digest());
    }
}
