package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Fail-closed handoff lifecycle policy. It does not perform network dispatch. */
public final class HandoffTransitionPolicy {
    private static final Map<HandoffState, Set<HandoffState>> ALLOWED = new EnumMap<>(HandoffState.class);
    static {
        ALLOWED.put(HandoffState.VALIDATION_PENDING, EnumSet.of(HandoffState.BLOCKED, HandoffState.REJECTED, HandoffState.QUARANTINED, HandoffState.DISPATCH_PENDING, HandoffState.EXPIRED, HandoffState.CANCELLED));
        ALLOWED.put(HandoffState.BLOCKED, EnumSet.of(HandoffState.VALIDATION_PENDING, HandoffState.QUARANTINED, HandoffState.REJECTED, HandoffState.CANCELLED));
        ALLOWED.put(HandoffState.QUARANTINED, EnumSet.of(HandoffState.BLOCKED, HandoffState.REJECTED, HandoffState.CANCELLED));
        ALLOWED.put(HandoffState.DISPATCH_PENDING, EnumSet.of(HandoffState.DISPATCHED, HandoffState.BLOCKED, HandoffState.EXPIRED, HandoffState.CANCELLED));
        ALLOWED.put(HandoffState.DISPATCHED, EnumSet.of(HandoffState.RECEIPT_CONFIRMED, HandoffState.PROCESSING_FAILED, HandoffState.EXPIRED));
        ALLOWED.put(HandoffState.RECEIPT_CONFIRMED, EnumSet.of(HandoffState.PROCESSING_CONFIRMED, HandoffState.PROCESSING_FAILED));
        ALLOWED.put(HandoffState.PROCESSING_CONFIRMED, EnumSet.noneOf(HandoffState.class));
        ALLOWED.put(HandoffState.PROCESSING_FAILED, EnumSet.noneOf(HandoffState.class));
        ALLOWED.put(HandoffState.REJECTED, EnumSet.noneOf(HandoffState.class));
        ALLOWED.put(HandoffState.EXPIRED, EnumSet.noneOf(HandoffState.class));
        ALLOWED.put(HandoffState.CANCELLED, EnumSet.noneOf(HandoffState.class));
    }

    public HandoffTransition validate(HandoffState from, HandoffState to, Instant occurredAt,
                                      String actorId, String reasonCode, String evidenceReference) {
        if (from == null || to == null || !ALLOWED.get(from).contains(to)) {
            throw new DomainException("UDE-DOM-009", "Illegal handoff lifecycle transition");
        }
        if (occurredAt == null || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-009",
                    "Handoff transition requires actor, time, reason and evidence");
        }
        if (to == HandoffState.DISPATCHED && !reasonCode.startsWith("GATEWAY_DISPATCH_")) {
            throw new DomainException("UDE-DOM-009", "Gateway dispatch evidence is required");
        }
        if (to == HandoffState.RECEIPT_CONFIRMED && !reasonCode.startsWith("RECIPIENT_RECEIPT_")) {
            throw new DomainException("UDE-DOM-009", "Recipient receipt evidence is required");
        }
        if (to == HandoffState.PROCESSING_CONFIRMED && !reasonCode.startsWith("PROCESSING_")) {
            throw new DomainException("UDE-DOM-009", "Processing confirmation evidence is required");
        }
        return new HandoffTransition(from, to, occurredAt, actorId, reasonCode, evidenceReference);
    }
}
