package com.vvn01.ude.port;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;

/** Minimal append-only audit fact; contains references, not raw payload or secrets. */
public record ExchangeAuditEvent(
        String eventId,
        ExchangeId exchangeId,
        String eventCode,
        String actorId,
        Instant occurredAt,
        String evidenceReference) {
    public ExchangeAuditEvent {
        require(eventId, "eventId");
        if (exchangeId == null || occurredAt == null) {
            throw new DomainException("UDE-DOM-001", "exchangeId and occurredAt are required");
        }
        require(eventCode, "eventCode");
        require(actorId, "actorId");
        require(evidenceReference, "evidenceReference");
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
