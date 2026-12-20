package com.vvn01.ude.service;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.provenance.ProvenanceReport;
import com.vvn01.ude.validation.ValidationReport;
import java.util.List;

/** Read-only preflight result. READY means eligible for a separately authorized handoff step, not dispatched. */
public record ExchangePreflightResult(
        boolean contractSupported,
        ValidationReport validationReport,
        ProvenanceReport provenanceReport,
        boolean payloadIntegrityVerified,
        boolean authorizationAccepted,
        List<String> blockers) {
    public ExchangePreflightResult {
        blockers = List.copyOf(blockers == null ? List.of() : blockers);
        if (blockers.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new DomainException("UDE-DOM-001", "Blocker codes must be non-blank");
        }
        if (!contractSupported
                && !blockers.contains("CONTRACT_UNSUPPORTED")
                && !blockers.contains("CONTRACT_REGISTRY_UNAVAILABLE")) {
            throw new DomainException("UDE-DOM-001",
                    "Unsupported or unavailable contract registry must be recorded as a blocker");
        }
    }

    public boolean readyForHandoff() {
        return contractSupported && validationReport != null
                && validationReport.outcome() == com.vvn01.ude.validation.ValidationOutcome.PASS
                && provenanceReport != null
                && provenanceReport.sourceVerification() == com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED
                && provenanceReport.chainCompleteness() == com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED
                && provenanceReport.integrity() == com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED
                && payloadIntegrityVerified
                && authorizationAccepted && blockers.isEmpty();
    }
}
