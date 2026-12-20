package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;

/**
 * Stable deduplication identity for a handoff attempt.
 *
 * Equality is scoped to the exchange, recipient and caller-supplied key.
 * This value object does not itself provide atomic deduplication: an adapter
 * must enforce uniqueness transactionally in its durable store.
 */
public record HandoffDeduplicationKey(
        ExchangeId exchangeId,
        String recipientSystemId,
        String idempotencyKey) {

    public HandoffDeduplicationKey {
        if (exchangeId == null) {
            throw new DomainException("UDE-DOM-010", "exchangeId is required");
        }
        requireBounded(recipientSystemId, "recipientSystemId");
        requireBounded(idempotencyKey, "idempotencyKey");
    }

    private static void requireBounded(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-010", field + " must be 1..256 non-blank characters");
        }
    }
}
