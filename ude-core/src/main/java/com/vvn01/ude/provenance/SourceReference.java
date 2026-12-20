package com.vvn01.ude.provenance;

import com.vvn01.ude.common.DomainException;

/** Opaque source locator; it is not itself proof that the source is authentic. */
public record SourceReference(String referenceId, String sourceSystem, String collectedBy) {
    public SourceReference {
        require(referenceId, "referenceId");
        require(sourceSystem, "sourceSystem");
        require(collectedBy, "collectedBy");
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
