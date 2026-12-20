package com.vvn01.ude.quarantine;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Immutable, evidence-bearing quarantine lifecycle event. */
public record QuarantineTransition(
        QuarantineState from,
        QuarantineState to,
        Instant occurredAt,
        String actorId,
        String reasonCode,
        String evidenceReference) {
    public QuarantineTransition {
        if (from == null || to == null || occurredAt == null
                || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-010", "Quarantine transition requires complete evidence");
        }
        if (from == to) {
            throw new DomainException("UDE-DOM-010", "Quarantine state must change");
        }
    }
}
