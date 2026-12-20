package com.vvn01.ude.trust;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Trust dimensions are independent observations, never collapsed into a numeric score. */
public record TrustRecord(
        ExchangeId exchangeId,
        TrustState sourceIdentityState,
        TrustState contentValidationState,
        TrustState authorizationState,
        TrustState disputeState,
        TrustState humanApprovalState,
        List<String> evidenceReferences,
        String policyVersion,
        String assessedBy,
        Instant assessedAt,
        Instant expiresAt) {
    public TrustRecord {
        Objects.requireNonNull(exchangeId, "exchangeId");
        Objects.requireNonNull(sourceIdentityState, "sourceIdentityState");
        Objects.requireNonNull(contentValidationState, "contentValidationState");
        Objects.requireNonNull(authorizationState, "authorizationState");
        Objects.requireNonNull(disputeState, "disputeState");
        Objects.requireNonNull(humanApprovalState, "humanApprovalState");
        evidenceReferences = List.copyOf(Objects.requireNonNull(evidenceReferences, "evidenceReferences"));
        require(policyVersion, "policyVersion");
        require(assessedBy, "assessedBy");
        Objects.requireNonNull(assessedAt, "assessedAt");
        if (expiresAt != null && !expiresAt.isAfter(assessedAt)) {
            throw new DomainException("UDE-DOM-002", "Trust record expiry must follow assessment time");
        }
        if (evidenceReferences.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new DomainException("UDE-DOM-001", "Evidence references must be non-blank");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
