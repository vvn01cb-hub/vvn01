package com.vvn01.ude.validation;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Immutable observation tied to a specific validator and policy/schema versions. */
public record ValidationReport(
        ExchangeId exchangeId,
        String validationRunId,
        ValidationOutcome outcome,
        List<ValidationIssue> issues,
        String validatorIdentity,
        String validatorVersion,
        Instant evaluatedAt,
        String policyVersion,
        String schemaVersion) {

    public ValidationReport {
        Objects.requireNonNull(exchangeId, "exchangeId");
        require(validationRunId, "validationRunId");
        Objects.requireNonNull(outcome, "outcome");
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
        require(validatorIdentity, "validatorIdentity");
        require(validatorVersion, "validatorVersion");
        Objects.requireNonNull(evaluatedAt, "evaluatedAt");
        require(policyVersion, "policyVersion");
        require(schemaVersion, "schemaVersion");
        if (outcome == ValidationOutcome.PASS && issues.stream().anyMatch(
                issue -> issue.severity() == ValidationSeverity.ERROR
                      || issue.severity() == ValidationSeverity.BLOCKER)) {
            throw new DomainException("UDE-DOM-001", "PASS report cannot contain ERROR or BLOCKER issues");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
