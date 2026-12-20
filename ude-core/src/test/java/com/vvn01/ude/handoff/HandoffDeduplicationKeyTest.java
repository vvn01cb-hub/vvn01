package com.vvn01.ude.handoff;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import org.junit.jupiter.api.Test;

class HandoffDeduplicationKeyTest {
    @Test
    void sameExchangeRecipientAndKeyProduceEqualDeduplicationIdentity() {
        HandoffDeduplicationKey first = new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), "system-a", "request-777");
        HandoffDeduplicationKey retry = new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), "system-a", "request-777");

        assertEquals(first, retry);
        assertEquals(first.hashCode(), retry.hashCode());
    }

    @Test
    void deduplicationIdentityIsScopedByExchangeAndRecipient() {
        HandoffDeduplicationKey baseline = new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), "system-a", "request-777");
        HandoffDeduplicationKey otherExchange = new HandoffDeduplicationKey(
                new ExchangeId("ex-101"), "system-a", "request-777");
        HandoffDeduplicationKey otherRecipient = new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), "system-b", "request-777");

        assertNotEquals(baseline, otherExchange);
        assertNotEquals(baseline, otherRecipient);
    }

    @Test
    void rejectsMissingOrOversizedDeduplicationFields() {
        assertThrows(DomainException.class, () -> new HandoffDeduplicationKey(
                null, "system-a", "request-777"));
        assertThrows(DomainException.class, () -> new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), " ", "request-777"));
        assertThrows(DomainException.class, () -> new HandoffDeduplicationKey(
                new ExchangeId("ex-100"), "system-a", "x".repeat(257)));
    }
}
