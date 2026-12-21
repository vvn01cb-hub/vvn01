package com.scamtruth.integration;

import com.scamtruth.terminal.TerminalChannel;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationLedgerServiceTests {
    @Test
    void recordsEveryIngressWithoutChangingTheCanonicalIds() {
        var repository = new InMemoryRepository();
        var service = new IntegrationLedgerService(repository);
        var input = new CanonicalInput("case-1", "event-1", "trace-1", TerminalChannel.LINE,
            "LINE", "可疑訊息", Instant.parse("2026-09-05T00:00:00Z"));

        service.inputReceived(input);
        service.analysisReused(input);

        assertEquals(2, repository.events.size());
        assertEquals("case-1", repository.events.get(0).caseId());
        assertEquals("trace-1", repository.events.get(0).traceId());
        assertEquals(TerminalChannel.LINE.name(), repository.events.get(0).channel());
        assertEquals(IntegrationEvent.EventType.INPUT_RECEIVED, repository.events.get(0).type());
        assertEquals(IntegrationEvent.EventType.ANALYSIS_REUSED, repository.events.get(1).type());
    }

    private static final class InMemoryRepository implements IntegrationEventRepository {
        final List<IntegrationEvent> events = new ArrayList<>();
        public void append(IntegrationEvent event) { events.add(event); }
        public List<IntegrationEvent> findByCaseId(String caseId) {
            return events.stream().filter(e -> e.caseId().equals(caseId)).toList();
        }
        public long countByCaseId(String caseId) { return findByCaseId(caseId).size(); }
    }
}
