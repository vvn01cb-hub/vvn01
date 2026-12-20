package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;

/** Immutable SHA-256 fingerprint of the canonical handoff request, not its raw payload. */
public record RequestFingerprint(String algorithm, String digestHex) {
    public RequestFingerprint {
        if (!"SHA-256".equals(algorithm) || digestHex == null
                || !digestHex.matches("[0-9a-f]{64}")) {
            throw new DomainException("UDE-IDEMP-001",
                    "fingerprint must be a lowercase SHA-256 digest");
        }
    }
}
