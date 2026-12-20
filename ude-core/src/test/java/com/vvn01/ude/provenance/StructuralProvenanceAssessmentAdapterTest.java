package com.vvn01.ude.provenance;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StructuralProvenanceAssessmentAdapterTest {
    private final ExchangeEnvelope envelope = new ExchangeEnvelope(
            "contract.sample", new ContractVersion("1.0.0"), new ExchangeId("exchange-1"),
            "correlation-1", "idempotency-1", Instant.EPOCH, Instant.EPOCH.plusSeconds(60),
            "producer", "consumer", "PURPOSE_TEST", "INTERNAL", "approval-1", "payload-1",
            new PayloadIntegrity("SHA-256", new byte[32], "CANONICAL_JSON_V1", Instant.EPOCH));

    private ProvenanceMetadata metadata() {
        return new ProvenanceMetadata(
                List.of(new SourceReference("source-1", "USER_PROVIDED", "collector-1")),
                "USER_UPLOAD", Instant.EPOCH,
                List.of(new TransformationRecord("process-1", "NORMALIZE",
                        Instant.EPOCH.plusSeconds(1), "input-digest", "output-digest")),
                List.of());
    }

    @Test
    void structurallyCompleteMetadataNeverBecomesVerified() {
        StructuralProvenanceAssessmentAdapter adapter = new StructuralProvenanceAssessmentAdapter(
                id -> {
                    assertEquals(envelope.exchangeId(), id);
                    return Optional.of(new BoundProvenanceMetadata(id, metadata()));
                }, new ProvenanceStructureValidator());

        ProvenanceReport report = adapter.assess(envelope);

        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.sourceVerification());
        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.chainCompleteness());
        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.integrity());
        assertTrue(report.evidenceReferences().isEmpty());
        assertTrue(report.limitations().contains("SOURCE_AUTHENTICITY_NOT_VERIFIED"));
    }

    @Test
    void missingMetadataIsIncomplete() {
        StructuralProvenanceAssessmentAdapter adapter = new StructuralProvenanceAssessmentAdapter(
                ignored -> Optional.empty(), new ProvenanceStructureValidator());

        ProvenanceReport report = adapter.assess(envelope);

        assertEquals(ProvenanceOutcome.INCOMPLETE, report.sourceVerification());
        assertEquals(ProvenanceOutcome.INCOMPLETE, report.chainCompleteness());
        assertEquals(ProvenanceOutcome.INCOMPLETE, report.integrity());
        assertTrue(report.limitations().contains("PROVENANCE_METADATA_UNAVAILABLE"));
    }

    @Test
    void metadataBoundToAnotherExchangeIsRejected() {
        StructuralProvenanceAssessmentAdapter adapter = new StructuralProvenanceAssessmentAdapter(
                ignored -> Optional.of(new BoundProvenanceMetadata(
                        new ExchangeId("exchange-other"), metadata())),
                new ProvenanceStructureValidator());

        ProvenanceReport report = adapter.assess(envelope);

        assertEquals(ProvenanceOutcome.INCOMPLETE, report.sourceVerification());
        assertTrue(report.limitations().contains("PROVENANCE_EXCHANGE_BINDING_MISMATCH"));
    }

    @Test
    void resolverFailureFailsClosed() {
        StructuralProvenanceAssessmentAdapter adapter = new StructuralProvenanceAssessmentAdapter(
                ignored -> { throw new IllegalStateException("resolver unavailable"); },
                new ProvenanceStructureValidator());

        ProvenanceReport report = adapter.assess(envelope);

        assertEquals(ProvenanceOutcome.INCOMPLETE, report.sourceVerification());
        assertTrue(report.limitations().contains("PROVENANCE_METADATA_RESOLUTION_FAILED"));
    }

    @Test
    void structurallyInvalidMetadataIsNotReportedAsComplete() {
        ProvenanceMetadata invalid = new ProvenanceMetadata(
                List.of(), "USER_UPLOAD", Instant.EPOCH, List.of(), List.of());
        StructuralProvenanceAssessmentAdapter adapter = new StructuralProvenanceAssessmentAdapter(
                id -> Optional.of(new BoundProvenanceMetadata(id, invalid)),
                new ProvenanceStructureValidator());

        ProvenanceReport report = adapter.assess(envelope);

        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.sourceVerification());
        assertEquals(ProvenanceOutcome.INCOMPLETE, report.chainCompleteness());
        assertEquals(ProvenanceOutcome.NOT_VERIFIED, report.integrity());
        assertTrue(report.limitations().contains("SOURCE_LIST_EMPTY"));
    }
}
