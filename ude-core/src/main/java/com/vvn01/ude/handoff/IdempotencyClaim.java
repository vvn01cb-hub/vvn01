package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Atomic claim request; the candidate reference is used only for first acceptance. */
public record IdempotencyClaim(
        HandoffDeduplicationKey key,
        RequestFingerprint fingerprint,
        String candidateHandoffReference,
        Instant requestedAt) {
    public IdempotencyClaim {
        if (key == null || fingerprint == null || requestedAt == null) {
            throw new DomainException("UDE-IDEMP-003", "key, fingerprint and requestedAt are required");
        }
        if (candidateHandoffReference == null || candidateHandoffReference.isBlank()
                || candidateHandoffReference.length() > 256) {
            throw new DomainException("UDE-IDEMP-003",
                    "candidate handoff reference is required and bounded");
        }
    }
}
