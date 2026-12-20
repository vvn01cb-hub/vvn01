package com.vvn01.ude.quarantine;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Immutable quarantine snapshot; resolution is represented by a new record/version. */
public record QuarantineRecord(
        String quarantineId,
        ExchangeId exchangeId,
        String reasonCode,
        List<String> triggeringValidationReferences,
        String preservedArtifactReference,
        String preservedArtifactDigest,
        List<CustodyEvent> custodyEvents,
        QuarantineState state,
        String resolutionActor,
        String resolutionEvidence,
        Instant resolvedAt) {

    public QuarantineRecord {
        require(quarantineId, "quarantineId");
        Objects.requireNonNull(exchangeId, "exchangeId");
        require(reasonCode, "reasonCode");
        triggeringValidationReferences = List.copyOf(
                Objects.requireNonNull(triggeringValidationReferences, "triggeringValidationReferences"));
        require(preservedArtifactReference, "preservedArtifactReference");
        require(preservedArtifactDigest, "preservedArtifactDigest");
        custodyEvents = List.copyOf(Objects.requireNonNull(custodyEvents, "custodyEvents"));
        Objects.requireNonNull(state, "state");

        Instant previousCustodyTime = null;
        for (CustodyEvent event : custodyEvents) {
            Objects.requireNonNull(event, "custodyEvents cannot contain null entries");
            if (previousCustodyTime != null && event.occurredAt().isBefore(previousCustodyTime)) {
                throw new DomainException("UDE-DOM-010",
                        "Custody events must be ordered by nondecreasing occurrence time");
            }
            previousCustodyTime = event.occurredAt();
        }

        if (triggeringValidationReferences.isEmpty() || triggeringValidationReferences.stream()
                .anyMatch(value -> value == null || value.isBlank())) {
            throw new DomainException("UDE-DOM-010", "At least one validation reference is required");
        }
        boolean resolved = state == QuarantineState.RELEASED
                || state == QuarantineState.REJECTED || state == QuarantineState.EXPIRED;
        if (resolved && (resolutionActor == null || resolutionActor.isBlank()
                || resolutionEvidence == null || resolutionEvidence.isBlank() || resolvedAt == null)) {
            throw new DomainException("UDE-DOM-010", "Resolved quarantine requires actor, evidence and time");
        }
        if (!resolved && (resolutionActor != null || resolutionEvidence != null || resolvedAt != null)) {
            throw new DomainException("UDE-DOM-010", "Unresolved quarantine cannot contain resolution fields");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-010", field + " is required and bounded");
        }
    }
}
