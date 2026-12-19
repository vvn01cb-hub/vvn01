package com.scamtruth.integration;

import java.time.Instant;

/** Immutable event in the durable cross-terminal ledger. */
public record IntegrationEvent(
    String eventId,
    String caseId,
    String traceId,
    EventType type,
    String channel,
    String source,
    Instant occurredAt,
    String details
) {
    public enum EventType {
        INPUT_RECEIVED, NORMALIZED, EVIDENCE_CREATED, UNKNOWN_CREATED,
        AI_ANALYSIS, RISK_CALCULATED, JUDGMENT_CREATED, HUMAN_REVIEW,
        VERIFICATION, LEARNING_FEEDBACK, ANALYSIS_REUSED
    }
}
