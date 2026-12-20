package com.vvn01.ude.provenance;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProvenanceMetadataTest {
    @Test
    void emptySourceListIsExplicitlyIncomplete() {
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                List.of(), "USER_SUBMISSION", Instant.EPOCH, List.of(), List.of());

        assertEquals(ProvenanceOutcome.INCOMPLETE, metadata.sourceOutcome());
    }

    @Test
    void suppliedSourceDoesNotBecomeVerifiedWithoutAssessment() {
        SourceReference source = new SourceReference(
                "source-1", "USER_PROVIDED", "ref-1", "sha256:abc", Instant.EPOCH);
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                List.of(source), "USER_SUBMISSION", Instant.EPOCH, List.of(), List.of());

        assertEquals(ProvenanceOutcome.NOT_VERIFIED, metadata.sourceOutcome());
    }

    @Test
    void sourceAndTransformationCollectionsAreImmutableSnapshots() {
        List<SourceReference> sources = new ArrayList<>();
        List<TransformationRecord> transformations = new ArrayList<>();
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                sources, "IMPORT", Instant.EPOCH, transformations, List.of());

        sources.add(new SourceReference(
                "source-2", "USER_PROVIDED", "ref-2", "sha256:def", Instant.EPOCH));
        assertTrue(metadata.sources().isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.sources().add(new SourceReference(
                        "source-3", "USER_PROVIDED", "ref-3", "sha256:ghi", Instant.EPOCH)));
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.transformations().add(new TransformationRecord(
                        "TRANSFORM_1", "1.0", "actor-1", Instant.EPOCH,
                        "input-ref", "output-ref", "evidence-ref")));
    }
}
