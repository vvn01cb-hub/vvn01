package com.vvn01.ude.provenance;

import java.util.List;

/** Structural-only result; never represents source authenticity or truth. */
public record ProvenanceStructureAssessment(
        boolean structurallyComplete,
        int sourceCount,
        int transformationCount,
        List<String> issues) {
    public ProvenanceStructureAssessment {
        issues = List.copyOf(issues);
    }
}
