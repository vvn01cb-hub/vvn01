package com.vvn01.ude.provenance;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Checks only the internal structure of supplied provenance metadata.
 * It does not authenticate sources, validate external references, prove
 * transformation correctness or upgrade any provenance outcome to VERIFIED.
 */
public final class ProvenanceStructureValidator {

    public ProvenanceStructureAssessment assess(ProvenanceMetadata metadata) {
        if (metadata == null) {
            return new ProvenanceStructureAssessment(false, 0, 0,
                    List.of("PROVENANCE_METADATA_MISSING"));
        }
        List<String> issues = new ArrayList<>();
        if (metadata.sources().isEmpty()) {
            issues.add("SOURCE_LIST_EMPTY");
        }

        Set<String> sourceIds = new HashSet<>();
        for (SourceReference source : metadata.sources()) {
            if (source == null) {
                issues.add("SOURCE_REFERENCE_MISSING");
            } else if (!sourceIds.add(source.referenceId())) {
                issues.add("SOURCE_REFERENCE_DUPLICATED");
            }
        }

        Set<String> parentRefs = new HashSet<>();
        for (String parent : metadata.parentArtifactReferences()) {
            if (!parentRefs.add(parent)) {
                issues.add("PARENT_ARTIFACT_REFERENCE_DUPLICATED");
            }
        }

        Instant previousTransformationAt = null;
        for (TransformationRecord transformation : metadata.transformations()) {
            if (transformation == null) {
                issues.add("TRANSFORMATION_RECORD_MISSING");
                continue;
            }
            if (previousTransformationAt != null
                    && transformation.occurredAt().isBefore(previousTransformationAt)) {
                issues.add("TRANSFORMATION_ORDER_INVALID");
            }
            if (transformation.occurredAt().isAfter(metadata.collectedAt())) {
                issues.add("TRANSFORMATION_AFTER_COLLECTION_TIME");
            }
            previousTransformationAt = transformation.occurredAt();
        }

        return new ProvenanceStructureAssessment(issues.isEmpty(),
                metadata.sources().size(), metadata.transformations().size(), issues);
    }
}
