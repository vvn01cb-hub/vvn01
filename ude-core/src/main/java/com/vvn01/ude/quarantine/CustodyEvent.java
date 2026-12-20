package com.vvn01.ude.quarantine;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Append-only custody evidence for a quarantined artifact. */
public record CustodyEvent(
        Instant occurredAt,
        String actorId,
        String actionCode,
        String artifactDigestReference,
        String evidenceReference) {
    public CustodyEvent {
        if (occurredAt == null) throw new DomainException("UDE-DOM-010", "Custody time is required");
        require(actorId, "actorId");
        require(actionCode, "actionCode");
        require(artifactDigestReference, "artifactDigestReference");
        require(evidenceReference, "evidenceReference");
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-010", field + " is required and bounded");
        }
    }
}
