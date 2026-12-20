package com.vvn01.ude.contract;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.time.Instant;
import java.util.Objects;

/**
 * Minimal immutable exchange envelope. Payload is represented by an opaque reference;
 * transport and payload serialization belong to adapter layers.
 */
public record ExchangeEnvelope(
        String contractId,
        ContractVersion schemaVersion,
        ExchangeId exchangeId,
        String correlationId,
        String idempotencyKey,
        Instant createdAt,
        Instant expiresAt,
        String producerSystemId,
        String consumerSystemId,
        String purposeCode,
        String classificationCode,
        String authorizationRef,
        String payloadReference,
        PayloadIntegrity payloadIntegrity) {

    public ExchangeEnvelope {
        require(contractId, "contractId");
        Objects.requireNonNull(schemaVersion, "schemaVersion");
        Objects.requireNonNull(exchangeId, "exchangeId");
        require(correlationId, "correlationId");
        require(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(expiresAt, "expiresAt");
        require(producerSystemId, "producerSystemId");
        require(consumerSystemId, "consumerSystemId");
        require(purposeCode, "purposeCode");
        require(classificationCode, "classificationCode");
        require(authorizationRef, "authorizationRef");
        require(payloadReference, "payloadReference");
        Objects.requireNonNull(payloadIntegrity, "payloadIntegrity");
        if (!expiresAt.isAfter(createdAt)) {
            throw new DomainException("UDE-DOM-002", "expiresAt must be later than createdAt");
        }
        if (producerSystemId.equals(consumerSystemId)) {
            throw new DomainException("UDE-DOM-001", "Producer and consumer must be distinct");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and must be bounded");
        }
    }
}
