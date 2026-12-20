package com.vvn01.ude.validation;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ValidationReportTest {
    private ValidationIssue issue(ValidationSeverity severity) {
        return new ValidationIssue("FIELD_INVALID", severity, "Field did not pass validation",
                "payload.field", "evidence-1");
    }

    @Test
    void passCannotContainErrorOrBlocker() {
        assertThrows(IllegalArgumentException.class, () -> new ValidationReport(
                new ExchangeId("ex-1"), "run-1", ValidationOutcome.PASS,
                List.of(issue(ValidationSeverity.ERROR)), "validator", "1.0",
                Instant.EPOCH, "policy-1", "schema-1"));
        assertThrows(IllegalArgumentException.class, () -> new ValidationReport(
                new ExchangeId("ex-2"), "run-2", ValidationOutcome.PASS,
                List.of(issue(ValidationSeverity.BLOCKER)), "validator", "1.0",
                Instant.EPOCH, "policy-1", "schema-1"));
    }

    @Test
    void passMayRetainNonBlockingWarnings() {
        ValidationReport report = new ValidationReport(
                new ExchangeId("ex-3"), "run-3", ValidationOutcome.PASS,
                List.of(issue(ValidationSeverity.WARNING)), "validator", "1.0",
                Instant.EPOCH, "policy-1", "schema-1");

        assertEquals(ValidationOutcome.PASS, report.outcome());
        assertEquals(ValidationSeverity.WARNING, report.issues().get(0).severity());
    }
}
