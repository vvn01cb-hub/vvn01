package com.vvn01.ude.contract;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ExchangeEnvelopeTest {
    private ExchangeEnvelope envelope(String producer, String consumer,
                                      Instant created, Instant expires) {
        return new ExchangeEnvelope(
                "contract.sample", new ContractVersion("1.0.0"),
                new ExchangeId("exchange-1"), "correlation-1", "idempotency-1",
                created, expires, producer, consumer, "PURPOSE_TEST",
                "INTERNAL", "approval-ref", "payload-ref",
                new PayloadIntegrity("SHA-256", new byte[32], "CANONICAL_JSON_V1", created));
    }

    @Test
    void producerAndConsumerMustBeDistinct() {
        assertThrows(IllegalArgumentException.class, () -> envelope(
                "system-a", "system-a", Instant.EPOCH, Instant.EPOCH.plusSeconds(10)));
    }

    @Test
    void expiryMustFollowCreationTime() {
        assertThrows(IllegalArgumentException.class, () -> envelope(
                "system-a", "system-b", Instant.EPOCH, Instant.EPOCH));
    }

    @Test
    void validEnvelopeRetainsExchangeAndPurposeBoundaries() {
        ExchangeEnvelope value = envelope(
                "system-a", "system-b", Instant.EPOCH, Instant.EPOCH.plusSeconds(10));

        assertEquals("system-a", value.producerSystemId());
        assertEquals("system-b", value.consumerSystemId());
        assertEquals("PURPOSE_TEST", value.purposeCode());
        assertEquals("idempotency-1", value.idempotencyKey());
    }
}
