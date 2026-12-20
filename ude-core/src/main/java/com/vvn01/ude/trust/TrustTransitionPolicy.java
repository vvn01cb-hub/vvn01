package com.vvn01.ude.trust;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Conservative transition guard. This policy records no authority and grants no approval.
 * A HUMAN_ reason-code prefix is a classification marker only; it does not
 * authenticate a person, verify approval evidence or authorize an operation.
 * Those checks belong to a trusted AuthorizationPolicyPort adapter.
 */
public final class TrustTransitionPolicy {
    private static final Map<TrustState, Set<TrustState>> ALLOWED = new EnumMap<>(TrustState.class);
    static {
        ALLOWED.put(TrustState.UNKNOWN, EnumSet.of(TrustState.SOURCE_VERIFIED, TrustState.CONTENT_VALIDATED, TrustState.DISPUTED, TrustState.REJECTED));
        ALLOWED.put(TrustState.SOURCE_VERIFIED, EnumSet.of(TrustState.CONTENT_VALIDATED, TrustState.DISPUTED, TrustState.REJECTED));
        ALLOWED.put(TrustState.CONTENT_VALIDATED, EnumSet.of(TrustState.HUMAN_APPROVED, TrustState.DISPUTED, TrustState.REJECTED));
        ALLOWED.put(TrustState.HUMAN_APPROVED, EnumSet.of(TrustState.DISPUTED, TrustState.REJECTED));
        ALLOWED.put(TrustState.DISPUTED, EnumSet.of(TrustState.SOURCE_VERIFIED, TrustState.CONTENT_VALIDATED, TrustState.HUMAN_APPROVED, TrustState.REJECTED));
        ALLOWED.put(TrustState.REJECTED, EnumSet.noneOf(TrustState.class));
    }

    public TrustTransition validate(TrustState from, TrustState to, String actorId,
                                    String reasonCode, String evidenceReference, Instant occurredAt) {
        if (from == null || to == null || !ALLOWED.get(from).contains(to)) {
            throw new DomainException("UDE-DOM-006", "Illegal trust-state transition");
        }
        if (occurredAt == null || actorId == null || actorId.isBlank()
                || reasonCode == null || reasonCode.isBlank()
                || evidenceReference == null || evidenceReference.isBlank()) {
            throw new DomainException("UDE-DOM-006",
                    "Trust transition requires actor, time, reason and evidence");
        }
        if (to == TrustState.SOURCE_VERIFIED && !reasonCode.startsWith("SOURCE_")) {
            throw new DomainException("UDE-DOM-006", "Source verification evidence is required");
        }
        if (to == TrustState.CONTENT_VALIDATED && !reasonCode.startsWith("CONTENT_")) {
            throw new DomainException("UDE-DOM-006", "Content validation evidence is required");
        }
        if (to == TrustState.HUMAN_APPROVED && !reasonCode.startsWith("HUMAN_")) {
            throw new DomainException("UDE-DOM-006", "Human approval evidence is required");
        }
        return new TrustTransition(from, to, occurredAt, actorId, reasonCode, evidenceReference);
    }
}
