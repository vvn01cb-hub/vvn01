package com.vvn01.ude.handoff;

/** Result of an atomic durable idempotency claim. */
public enum IdempotencyClaimStatus {
    FIRST_ACCEPTED,
    DUPLICATE_SAME_REQUEST,
    CONFLICT_DIFFERENT_REQUEST
}
