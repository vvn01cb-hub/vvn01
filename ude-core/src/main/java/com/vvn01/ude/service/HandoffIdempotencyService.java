package com.vvn01.ude.service;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.handoff.IdempotencyClaim;
import com.vvn01.ude.handoff.IdempotencyClaimResult;
import com.vvn01.ude.port.HandoffIdempotencyStore;
import java.util.Objects;

/**
 * Thin orchestration boundary for durable idempotency claims.
 * No dispatch occurs here; atomicity is the store adapter's responsibility.
 */
public final class HandoffIdempotencyService {
    private final HandoffIdempotencyStore store;

    public HandoffIdempotencyService(HandoffIdempotencyStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public IdempotencyClaimResult claim(IdempotencyClaim claim) {
        Objects.requireNonNull(claim, "claim");
        IdempotencyClaimResult result = store.claim(claim);
        if (result == null) {
            throw new DomainException("UDE-IDEMP-004",
                    "idempotency store returned no decision; handoff must remain blocked");
        }
        return result;
    }
}
