package com.vvn01.ude.port;

import com.vvn01.ude.handoff.IdempotencyClaim;
import com.vvn01.ude.handoff.IdempotencyClaimResult;

/**
 * Durable atomic idempotency boundary.
 *
 * Implementations MUST atomically enforce uniqueness over the complete key
 * tuple, persist first acceptance and initial state in one transaction, return
 * the existing handoff for an identical fingerprint, and report a conflict
 * without overwriting the original request when fingerprints differ.
 */
public interface HandoffIdempotencyStore {
    IdempotencyClaimResult claim(IdempotencyClaim claim);
}
