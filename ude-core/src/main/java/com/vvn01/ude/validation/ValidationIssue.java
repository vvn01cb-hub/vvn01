package com.vvn01.ude.validation;

import com.vvn01.ude.common.DomainException;

/** Safe issue description; evidence references are opaque identifiers. */
public record ValidationIssue(
        String code,
        ValidationSeverity severity,
        String description,
        String fieldPath,
        String evidenceReference) {

    public ValidationIssue {
        require(code, "code");
        if (severity == null) throw new DomainException("UDE-DOM-001", "severity is required");
        require(description, "description");
        if (fieldPath != null && fieldPath.length() > 512) {
            throw new DomainException("UDE-DOM-001", "fieldPath exceeds limit");
        }
        if (evidenceReference != null && evidenceReference.length() > 256) {
            throw new DomainException("UDE-DOM-001", "evidenceReference exceeds limit");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 1024) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
