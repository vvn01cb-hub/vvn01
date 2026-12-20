package com.vvn01.ude.service;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.handoff.*;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.port.HandoffIdempotencyStore;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HandoffIdempotencyServiceTest {
    private IdempotencyClaim claim() {
        return new IdempotencyClaim(
                new HandoffDeduplicationKey(new ExchangeId("exchange-1"),
                        "recipient-1", "key-1"),
                new RequestFingerprint("SHA-256", "a".repeat(64)),
                "candidate-handoff-1", Instant.parse("2026-12-20T00:00:00Z"));
    }

    @Test
    void returnsFirstAcceptanceFromAtomicStore() {
        HandoffIdempotencyStore store = ignored -> new IdempotencyClaimResult(
                IdempotencyClaimStatus.FIRST_ACCEPTED, "handoff-1", "PENDING");
        IdempotencyClaimResult result = new HandoffIdempotencyService(store).claim(claim());
        assertEquals(IdempotencyClaimStatus.FIRST_ACCEPTED, result.status());
        assertEquals("handoff-1", result.handoffReference());
    }

    @Test
    void returnsExistingReferenceForIdenticalDuplicate() {
        HandoffIdempotencyStore store = ignored -> new IdempotencyClaimResult(
                IdempotencyClaimStatus.DUPLICATE_SAME_REQUEST, "existing-handoff", "RECEIVED");
        IdempotencyClaimResult result = new HandoffIdempotencyService(store).claim(claim());
        assertEquals(IdempotencyClaimStatus.DUPLICATE_SAME_REQUEST, result.status());
        assertEquals("existing-handoff", result.handoffReference());
        assertEquals("RECEIVED", result.currentState());
    }

    @Test
    void preservesConflictDecisionForChangedFingerprint() {
        HandoffIdempotencyStore store = ignored -> new IdempotencyClaimResult(
                IdempotencyClaimStatus.CONFLICT_DIFFERENT_REQUEST, "original-handoff", "PENDING");
        IdempotencyClaimResult result = new HandoffIdempotencyService(store).claim(claim());
        assertEquals(IdempotencyClaimStatus.CONFLICT_DIFFERENT_REQUEST, result.status());
        assertEquals("original-handoff", result.handoffReference());
    }

    @Test
    void blocksWhenStoreReturnsNoDecision() {
        HandoffIdempotencyService service = new HandoffIdempotencyService(ignored -> null);
        assertThrows(DomainException.class, () -> service.claim(claim()));
    }

    @Test
    void rejectsMalformedFingerprint() {
        assertThrows(DomainException.class,
                () -> new RequestFingerprint("SHA-1", "a".repeat(40)));
        assertThrows(DomainException.class,
                () -> new RequestFingerprint("SHA-256", "A".repeat(64)));
    }
}
