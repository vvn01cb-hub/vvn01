package com.vvn01.ude.port;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.common.DomainException;
import org.junit.jupiter.api.Test;

class AuditChainLinkTest {
    private static final String ZERO_HASH = "0".repeat(64);
    private static final String EVENT_HASH = "a".repeat(64);

    @Test
    void acceptsWellFormedChainLinkMetadata() {
        AuditChainLink link = new AuditChainLink(
                1, "event-1", ZERO_HASH, EVENT_HASH, "SHA-256/v1");

        assertEquals(1, link.sequence());
        assertEquals(ZERO_HASH, link.previousEntryHash());
        assertEquals(EVENT_HASH, link.entryHash());
    }

    @Test
    void rejectsInvalidSequenceAndDigestShape() {
        assertThrows(DomainException.class, () -> new AuditChainLink(
                0, "event-1", ZERO_HASH, EVENT_HASH, "SHA-256/v1"));
        assertThrows(DomainException.class, () -> new AuditChainLink(
                1, "event-1", "bad", EVENT_HASH, "SHA-256/v1"));
        assertThrows(DomainException.class, () -> new AuditChainLink(
                1, "event-1", ZERO_HASH, EVENT_HASH, "MD5/v1"));
    }

    @Test
    void rejectsMissingEventAndUnsupportedCanonicalizationVersion() {
        assertThrows(DomainException.class, () -> new AuditChainLink(
                1, " ", ZERO_HASH, EVENT_HASH, "SHA-256/v1"));
        assertThrows(DomainException.class, () -> new AuditChainLink(
                1, "event-2", ZERO_HASH, EVENT_HASH, " "));
    }
}
