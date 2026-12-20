package com.vvn01.ude.quarantine;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Fail-closed quarantine lifecycle policy; validation never releases an artifact by itself. */
public final class QuarantineTransitionPolicy {
    private static final Map<QuarantineState, Set<QuarantineState>> ALLOWED =
            new EnumMap<>(QuarantineState.class);

    static {
        ALLOWED.put(QuarantineState.OPEN,
                EnumSet.of(QuarantineState.UNDER_REVIEW, QuarantineState.EXPIRED));
        ALLOWED.put(QuarantineState.UNDER_REVIEW,
                EnumSet.of(QuarantineState.RELEASED, QuarantineState.REJECTED, QuarantineState.EXPIRED));
        ALLOWED.put(QuarantineState.RELEASED, EnumSet.noneOf(QuarantineState.class));
        ALLOWED.put(QuarantineState.REJECTED, EnumSet.noneOf(QuarantineState.class));
        ALLOWED.put(QuarantineState.EXPIRED, EnumSet.noneOf(QuarantineState.class));
    }

    public QuarantineTransition validate(
            QuarantineState from, QuarantineState to, Instant occurredAt,
            String actorId, String reasonCode, String evidenceReference) {
        if (from == null || to == null || !ALLOWED.get(from).contains(to)) {
            throw new DomainException("UDE-DOM-010", "Illegal quarantine-state transition");
        }
        if (occurredAt == null || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-010", "Quarantine transition requires actor, time and evidence");
        }
        if (to == QuarantineState.RELEASED && !reasonCode.startsWith("RELEASE_APPROVED_")) {
            throw new DomainException("UDE-DOM-010", "Release approval evidence is required");
        }
        if (to == QuarantineState.REJECTED && !reasonCode.startsWith("REJECTION_RECORDED_")) {
            throw new DomainException("UDE-DOM-010", "Rejection evidence is required");
        }
        if (to == QuarantineState.EXPIRED && !reasonCode.startsWith("RETENTION_EXPIRED_")) {
            throw new DomainException("UDE-DOM-010", "Retention expiry evidence is required");
        }
        return new QuarantineTransition(from, to, occurredAt, actorId, reasonCode, evidenceReference);
    }
}
