package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;

/** Outcome returned by the durable idempotency store. */
public record IdempotencyClaimResult(
        IdempotencyClaimStatus status,
        String handoffReference,
        String currentState) {
    public IdempotencyClaimResult {
        if (status == null) {
            throw new DomainException("UDE-IDEMP-002", "claim status is required");
        }
        if (handoffReference == null || handoffReference.isBlank()
                || handoffReference.length() > 256) {
            throw new DomainException("UDE-IDEMP-002", "handoff reference is required and bounded");
        }
        if (currentState == null || currentState.isBlank() || currentState.length() > 64) {
            throw new DomainException("UDE-IDEMP-002", "current state is required and bounded");
        }
    }
}
