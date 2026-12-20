package com.vvn01.ude.provenance;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Append-only transformation evidence linking input and output artifact digests. */
public record TransformationRecord(
        String actorOrProcess,
        String operationCode,
        Instant occurredAt,
        String inputDigestReference,
        String outputDigestReference) {
    public TransformationRecord {
        require(actorOrProcess, "actorOrProcess");
        require(operationCode, "operationCode");
        if (occurredAt == null) throw new DomainException("UDE-DOM-001", "occurredAt is required");
        require(inputDigestReference, "inputDigestReference");
        require(outputDigestReference, "outputDigestReference");
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
