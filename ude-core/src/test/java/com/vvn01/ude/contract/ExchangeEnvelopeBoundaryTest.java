package com.vvn01.ude.contract;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ExchangeEnvelopeBoundaryTest {
    private ExchangeEnvelope validEnvelope() {
        return new ExchangeEnvelope(
                "contract.sample", new ContractVersion("1.0.0"),
                new ExchangeId("exchange-1"), "correlation-1", "idempotency-1",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(60),
                "producer", "consumer", "PURPOSE_TEST", "INTERNAL",
                "approval-ref", "payload-ref",
                new PayloadIntegrity("SHA-256", new byte[32], "CANONICAL_JSON_V1", Instant.EPOCH));
    }

    @Test
    void rejectsMissingRequiredContractIdentifier() {
        ExchangeEnvelope valid = validEnvelope();
        DomainException error = assertThrows(DomainException.class, () ->
                new ExchangeEnvelope(
                        " ", valid.schemaVersion(), valid.exchangeId(), valid.correlationId(),
                        valid.idempotencyKey(), valid.createdAt(), valid.expiresAt(),
                        valid.producerSystemId(), valid.consumerSystemId(), valid.purposeCode(),
                        valid.classificationCode(), valid.authorizationRef(), valid.payloadReference(),
                        valid.payloadIntegrity()));
        assertEquals("UDE-DOM-001", error.code());
    }

    @Test
    void rejectsOversizedEnvelopeTextField() {
        ExchangeEnvelope valid = validEnvelope();
        String oversized = "x".repeat(257);
        DomainException error = assertThrows(DomainException.class, () ->
                new ExchangeEnvelope(
                        valid.contractId(), valid.schemaVersion(), valid.exchangeId(),
                        valid.correlationId(), valid.idempotencyKey(), valid.createdAt(),
                        valid.expiresAt(), oversized, valid.consumerSystemId(), valid.purposeCode(),
                        valid.classificationCode(), valid.authorizationRef(), valid.payloadReference(),
                        valid.payloadIntegrity()));
        assertEquals("UDE-DOM-001", error.code());
    }

    @Test
    void rejectsNullIntegrityMetadata() {
        ExchangeEnvelope valid = validEnvelope();
        assertThrows(NullPointerException.class, () ->
                new ExchangeEnvelope(
                        valid.contractId(), valid.schemaVersion(), valid.exchangeId(),
                        valid.correlationId(), valid.idempotencyKey(), valid.createdAt(),
                        valid.expiresAt(), valid.producerSystemId(), valid.consumerSystemId(),
                        valid.purposeCode(), valid.classificationCode(), valid.authorizationRef(),
                        valid.payloadReference(), null));
    }
}
