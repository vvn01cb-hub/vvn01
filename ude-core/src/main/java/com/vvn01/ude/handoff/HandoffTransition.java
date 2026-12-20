package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Immutable lifecycle event; dispatch, receipt and processing are separate events. */
public record HandoffTransition(
        HandoffState from,
        HandoffState to,
        Instant occurredAt,
        String actorId,
        String reasonCode,
        String evidenceReference) {
    public HandoffTransition {
        if (from == null || to == null || occurredAt == null
                || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-009", "Handoff transition requires evidence and actor");
        }
        if (from == to) throw new DomainException("UDE-DOM-009", "Handoff state must change");
    }
}
