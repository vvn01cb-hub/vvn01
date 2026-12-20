package com.vvn01.ude.provenance;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Evidence-based provenance assessment from one named verifier version. */
public record ProvenanceReport(
        ExchangeId exchangeId,
        ProvenanceOutcome sourceVerification,
        ProvenanceOutcome chainCompleteness,
        ProvenanceOutcome integrity,
        String methodCode,
        String verifierVersion,
        List<String> evidenceReferences,
        List<String> limitations) {
    public ProvenanceReport {
        Objects.requireNonNull(exchangeId, "exchangeId");
        Objects.requireNonNull(sourceVerification, "sourceVerification");
        Objects.requireNonNull(chainCompleteness, "chainCompleteness");
        Objects.requireNonNull(integrity, "integrity");
        require(methodCode, "methodCode");
        require(verifierVersion, "verifierVersion");
        evidenceReferences = List.copyOf(Objects.requireNonNull(evidenceReferences, "evidenceReferences"));
        limitations = List.copyOf(Objects.requireNonNull(limitations, "limitations"));
        if (evidenceReferences.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new DomainException("UDE-DOM-005", "Evidence references must be non-blank");
        }
        if (limitations.stream().anyMatch(value -> value == null || value.isBlank())) {
            throw new DomainException("UDE-DOM-005", "Limitations must be non-blank");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-005", field + " is required and bounded");
        }
    }
}
