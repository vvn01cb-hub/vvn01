package com.vvn01.ude.provenance;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProvenanceReportTest {
    @Test
    void missingEvidenceDoesNotBecomeVerifiedAutomatically() {
        ProvenanceReport report = new ProvenanceReport(
                new ExchangeId("ex-1"), ProvenanceOutcome.NOT_VERIFIED,
                ProvenanceOutcome.INCOMPLETE, ProvenanceOutcome.NOT_APPLICABLE,
                "METHOD_1", "verifier-1", List.of(), List.of("No source record supplied"));

        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.sourceVerification());
        assertEquals(ProvenanceOutcome.INCOMPLETE, report.chainCompleteness());
        assertTrue(report.evidenceReferences().isEmpty());
        assertFalse(report.limitations().isEmpty());
    }

    @Test
    void evidenceAndLimitationsAreImmutable() {
        ProvenanceReport report = new ProvenanceReport(
                new ExchangeId("ex-2"), ProvenanceOutcome.VERIFIED,
                ProvenanceOutcome.VERIFIED, ProvenanceOutcome.VERIFIED,
                "METHOD_2", "verifier-2", List.of("evidence-1"), List.of("Scope is limited"));

        assertThrows(UnsupportedOperationException.class,
                () -> report.evidenceReferences().add("evidence-2"));
        assertThrows(UnsupportedOperationException.class,
                () -> report.limitations().add("new limitation"));
    }
}
