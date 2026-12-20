package com.vvn01.ude.provenance;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import java.util.List;

/** Immutable provenance chain; an empty source list is explicitly incomplete. */
public record ProvenanceMetadata(
        List<SourceReference> sources,
        String collectionMethodCode,
        Instant collectedAt,
        List<TransformationRecord> transformations,
        List<String> parentArtifactReferences) {
    public ProvenanceMetadata {
        sources = List.copyOf(sources == null ? List.of() : sources);
        transformations = List.copyOf(transformations == null ? List.of() : transformations);
        parentArtifactReferences = List.copyOf(
                parentArtifactReferences == null ? List.of() : parentArtifactReferences);
        if (collectionMethodCode == null || collectionMethodCode.isBlank()
                || collectionMethodCode.length() > 128 || collectedAt == null) {
            throw new DomainException("UDE-DOM-005", "Collection method and collectedAt are required");
        }
        if (parentArtifactReferences.stream().anyMatch(
                value -> value == null || value.isBlank() || value.length() > 256)) {
            throw new DomainException("UDE-DOM-005", "Parent artifact references must be valid");
        }
    }

    public ProvenanceOutcome sourceOutcome() {
        return sources.isEmpty() ? ProvenanceOutcome.INCOMPLETE : ProvenanceOutcome.NOT_VERIFIED;
    }
}
