package com.vvn01.ude.adapter.json;

import com.vvn01.ude.handoff.RequestFingerprint;
import com.vvn01.ude.port.CanonicalizationPort;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * Computes a SHA-256 fingerprint from caller-supplied canonical handoff-request
 * bytes. The caller must provide a canonicalizer for the exact request profile.
 */
public final class RequestFingerprintCalculator {

    public RequestFingerprint calculate(byte[] requestBytes,
                                        String requiredProfileId,
                                        CanonicalizationPort canonicalizer) {
        Objects.requireNonNull(requestBytes, "requestBytes");
        Objects.requireNonNull(requiredProfileId, "requiredProfileId");
        Objects.requireNonNull(canonicalizer, "canonicalizer");
        if (requestBytes.length == 0) {
            throw new IllegalArgumentException("UDE-IDEMP-005: request bytes must not be empty");
        }
        if (requiredProfileId.isBlank()
                || !requiredProfileId.equals(canonicalizer.profileId())) {
            throw new IllegalArgumentException(
                    "UDE-IDEMP-006: request canonicalization profile mismatch");
        }
        byte[] canonicalBytes = canonicalizer.canonicalize(requestBytes.clone());
        if (canonicalBytes == null || canonicalBytes.length == 0) {
            throw new IllegalArgumentException(
                    "UDE-IDEMP-007: canonicalizer returned no request bytes");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonicalBytes);
            return new RequestFingerprint("SHA-256",
                    java.util.HexFormat.of().formatHex(digest));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }
}
