package com.vvn01.ude.trust;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Immutable evidence-bearing trust-state transition event. */
public record TrustTransition(
        TrustState from,
        TrustState to,
        Instant occurredAt,
        String actorId,
        String reasonCode,
        String evidenceReference) {
    public TrustTransition {
        if (from == null || to == null || occurredAt == null
                || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-006", "Trust transition requires complete evidence");
        }
        if (from == to) {
            throw new DomainException("UDE-DOM-006", "Trust state must change");
        }
    }
}
