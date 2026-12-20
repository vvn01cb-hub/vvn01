package com.vvn01.ude.audit;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.port.AuditChainLink;
import com.vvn01.ude.port.ExchangeAuditEvent;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class AuditChainIntegrityServiceTest {
    private final AuditChainIntegrityService service = new AuditChainIntegrityService();

    private ExchangeAuditEvent event(String id, String actor) {
        return new ExchangeAuditEvent(id, new ExchangeId("exchange-1"),
                "EXCHANGE_ACCEPTED", actor, Instant.parse("2026-12-20T00:00:00Z"),
                "evidence:" + id);
    }

    private List<AuditChainLink> links(List<ExchangeAuditEvent> events) {
        String previous = service.genesisHash();
        java.util.ArrayList<AuditChainLink> result = new java.util.ArrayList<>();
        long sequence = 1;
        for (ExchangeAuditEvent event : events) {
            AuditChainLink link = service.createLink(sequence++, event, previous);
            result.add(link);
            previous = link.entryHash();
        }
        return List.copyOf(result);
    }

    @Test
    void verifiesTwoEntryChain() {
        List<ExchangeAuditEvent> events = List.of(event("event-1", "actor-a"),
                event("event-2", "actor-b"));
        assertTrue(service.verify(events, links(events)));
    }

    @Test
    void detectsEventMutation() {
        List<ExchangeAuditEvent> original = List.of(event("event-1", "actor-a"));
        List<AuditChainLink> originalLinks = links(original);
        assertFalse(service.verify(List.of(event("event-1", "actor-tampered")), originalLinks));
    }

    @Test
    void detectsPreviousHashTampering() {
        List<ExchangeAuditEvent> events = List.of(event("event-1", "actor-a"),
                event("event-2", "actor-b"));
        List<AuditChainLink> original = links(events);
        AuditChainLink second = original.get(1);
        AuditChainLink altered = new AuditChainLink(second.sequence(), second.eventId(),
                "f".repeat(64), second.entryHash(), second.canonicalizationVersion());
        assertFalse(service.verify(events, List.of(original.get(0), altered)));
    }

    @Test
    void detectsSequenceGap() {
        List<ExchangeAuditEvent> events = List.of(event("event-1", "actor-a"));
        AuditChainLink original = links(events).get(0);
        AuditChainLink altered = new AuditChainLink(2, original.eventId(),
                original.previousEntryHash(), original.entryHash(),
                original.canonicalizationVersion());
        assertFalse(service.verify(events, List.of(altered)));
    }

    @Test
    void detectsEventOrderMismatchAndDuplicateIds() {
        List<ExchangeAuditEvent> events = List.of(event("event-1", "actor-a"),
                event("event-2", "actor-b"));
        List<AuditChainLink> original = links(events);
        assertFalse(service.verify(List.of(events.get(1), events.get(0)), original));
        assertFalse(service.verify(List.of(events.get(0), events.get(0)), original));
    }

    @Test
    void rejectsMalformedPreviousHashWhenCreatingLink() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createLink(1, event("event-1", "actor-a"), "not-a-hash"));
    }
    @Test
    void normalizesUppercasePreviousDigestBeforeHashing() {
        String uppercase = "A".repeat(64);
        AuditChainLink link = service.createLink(1, event("event-uppercase", "actor-a"), uppercase);
        assertEquals(uppercase.toLowerCase(java.util.Locale.ROOT), link.previousEntryHash());
    }

    @Test
    void rejectsEmptyChainAsUnverified() {
        assertFalse(service.verify(List.of(), List.of()));
    }

}
