package com.vvn01.ude.provenance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProvenanceStructureValidatorTest {
    private final ProvenanceStructureValidator validator = new ProvenanceStructureValidator();

    @Test
    void acceptsOrderedNonDuplicatedStructureWithoutClaimingAuthenticity() {
        Instant collectedAt = Instant.parse("2026-12-20T00:10:00Z");
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                List.of(new SourceReference("source-1", "USER_PROVIDED", "collector-1")),
                "USER_UPLOAD", collectedAt,
                List.of(new TransformationRecord("process-1", "NORMALIZE",
                        Instant.parse("2026-12-20T00:05:00Z"), "digest-in", "digest-out")),
                List.of("parent-1"));
        ProvenanceStructureAssessment result = validator.assess(metadata);
        assertTrue(result.structurallyComplete());
        assertEquals(1, result.sourceCount());
        assertEquals(1, result.transformationCount());
    }

    @Test
    void rejectsEmptySourceList() {
        ProvenanceMetadata metadata = new ProvenanceMetadata(List.of(), "USER_UPLOAD",
                Instant.EPOCH, List.of(), List.of());
        ProvenanceStructureAssessment result = validator.assess(metadata);
        assertFalse(result.structurallyComplete());
        assertTrue(result.issues().contains("SOURCE_LIST_EMPTY"));
    }

    @Test
    void rejectsDuplicateSourceAndParentReferences() {
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                List.of(new SourceReference("source-1", "A", "collector"),
                        new SourceReference("source-1", "B", "collector")),
                "USER_UPLOAD", Instant.EPOCH, List.of(), List.of("parent-1", "parent-1"));
        ProvenanceStructureAssessment result = validator.assess(metadata);
        assertFalse(result.structurallyComplete());
        assertTrue(result.issues().contains("SOURCE_REFERENCE_DUPLICATED"));
        assertTrue(result.issues().contains("PARENT_ARTIFACT_REFERENCE_DUPLICATED"));
    }

    @Test
    void rejectsOutOfOrderTransformationsAndEventsAfterCollection() {
        Instant collectedAt = Instant.parse("2026-12-20T00:10:00Z");
        ProvenanceMetadata metadata = new ProvenanceMetadata(
                List.of(new SourceReference("source-1", "A", "collector")),
                "USER_UPLOAD", collectedAt,
                List.of(
                        new TransformationRecord("p1", "STEP_1",
                                Instant.parse("2026-12-20T00:08:00Z"), "d1", "d2"),
                        new TransformationRecord("p2", "STEP_2",
                                Instant.parse("2026-12-20T00:06:00Z"), "d2", "d3"),
                        new TransformationRecord("p3", "STEP_3",
                                Instant.parse("2026-12-20T00:11:00Z"), "d3", "d4")),
                List.of());
        ProvenanceStructureAssessment result = validator.assess(metadata);
        assertFalse(result.structurallyComplete());
        assertTrue(result.issues().contains("TRANSFORMATION_ORDER_INVALID"));
        assertTrue(result.issues().contains("TRANSFORMATION_AFTER_COLLECTION_TIME"));
    }

    @Test
    void reportsMissingMetadataAsIncomplete() {
        ProvenanceStructureAssessment result = validator.assess(null);
        assertFalse(result.structurallyComplete());
        assertTrue(result.issues().contains("PROVENANCE_METADATA_MISSING"));
    }
}
