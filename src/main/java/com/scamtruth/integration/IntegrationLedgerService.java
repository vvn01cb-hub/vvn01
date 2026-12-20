package com.scamtruth.integration;

import com.scamtruth.result.AnalysisResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Single write boundary for the durable cross-terminal event ledger. */
@Service
public class IntegrationLedgerService {
    private final IntegrationEventRepository repository;

    public IntegrationLedgerService(IntegrationEventRepository repository) {
        this.repository = repository;
    }

    public void inputReceived(CanonicalInput input) {
        append(input, input.eventId(), IntegrationEvent.EventType.INPUT_RECEIVED,
            "raw-preserved=false;input-sanitized=true");
    }

    public void analysisCreated(CanonicalInput input, AnalysisResult result) {
        append(input, IntegrationEvent.EventType.JUDGMENT_CREATED,
            "riskLevel=" + result.decision().riskLevel()
                + ";routing=" + result.decision().routing()
                + ";unknownCount=" + result.unknowns().unknowns().size());
    }

    public void analysisReused(CanonicalInput input) {
        append(input, IntegrationEvent.EventType.ANALYSIS_REUSED,
            "case-already-exists=true;new-ingress-event-preserved=true");
    }

    public void normalized(CanonicalInput input, String normalizedText) {
        append(input, IntegrationEvent.EventType.NORMALIZED,
            "normalized-length=" + (normalizedText == null ? 0 : normalizedText.length()));
    }

    public List<IntegrationEvent> findByCaseId(String caseId) {
        return repository.findByCaseId(caseId);
    }

    public long countByCaseId(String caseId) {
        return repository.countByCaseId(caseId);
    }

    private void append(CanonicalInput input, IntegrationEvent.EventType type, String details) {
        append(input, UUID.randomUUID().toString(), type, details);
    }

    private void append(CanonicalInput input, String eventId, IntegrationEvent.EventType type, String details) {
        repository.append(new IntegrationEvent(
            eventId, input.caseId(), input.traceId(), type,
            input.channel().name(), input.source(), Instant.now(), details));
    }
}
