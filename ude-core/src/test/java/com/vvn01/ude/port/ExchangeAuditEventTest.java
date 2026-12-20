package com.vvn01.ude.port;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ExchangeAuditEventTest {
    @Test
    void auditEventContainsReferencesAndIdentityNotPayloadBytes() {
        ExchangeAuditEvent event = new ExchangeAuditEvent(
                "event-1", new ExchangeId("ex-1"), "HANDOFF_RECORDED",
                "service-ude", Instant.EPOCH, "evidence-ref-1");

        assertEquals("HANDOFF_RECORDED", event.eventCode());
        assertEquals("evidence-ref-1", event.evidenceReference());
        assertEquals(new ExchangeId("ex-1"), event.exchangeId());
    }

    @Test
    void requiredAuditFieldsCannotBeBlankOrMissing() {
        assertThrows(IllegalArgumentException.class, () -> new ExchangeAuditEvent(
                "event-2", new ExchangeId("ex-2"), " ", "service-ude",
                Instant.EPOCH, "evidence-ref-2"));
        assertThrows(IllegalArgumentException.class, () -> new ExchangeAuditEvent(
                "event-3", new ExchangeId("ex-3"), "QUARANTINE_OPENED", "service-ude",
                Instant.EPOCH, ""));
    }

    @Test
    void auditReferencesAreBounded() {
        assertThrows(IllegalArgumentException.class, () -> new ExchangeAuditEvent(
                "e".repeat(257), new ExchangeId("ex-4"), "AUDIT_EVENT",
                "service-ude", Instant.EPOCH, "evidence-ref-4"));
    }
}
