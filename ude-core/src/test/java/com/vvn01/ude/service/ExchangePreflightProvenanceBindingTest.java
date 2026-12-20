package com.vvn01.ude.service;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.authorization.ScopedApproval;
import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.provenance.ProvenanceOutcome;
import com.vvn01.ude.provenance.ProvenanceReport;
import com.vvn01.ude.validation.ValidationOutcome;
import com.vvn01.ude.validation.ValidationReport;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExchangePreflightProvenanceBindingTest {

    private ExchangeEnvelope envelope() {
        return new ExchangeEnvelope("contract.sample", new ContractVersion("1.0.0"),
                new ExchangeId("ex-1"), "corr-1", "idem-1",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "producer", "consumer", "PURPOSE_TEST", "INTERNAL",
                "approval-ref", "payload-ref",
                new PayloadIntegrity("SHA-256", new byte[32], "CANONICAL_JSON_V1", Instant.EPOCH));
    }

    @Test
    void provenanceReportForDifferentExchangeCannotBeAccepted() {
        ExchangeEnvelope envelope = envelope();
        ScopedApproval approval = new ScopedApproval("approval-ref", "human-1", "PURPOSE_TEST",
                envelope.payloadIntegrity().digestHex(), "consumer", "DATA_HANDOFF",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
        ValidationReport validation = new ValidationReport(new ExchangeId("ex-1"), "run-1",
                ValidationOutcome.PASS, List.of(), "schema-validator", "1.0",
                Instant.EPOCH, "policy-1", "1.0.0");
        ProvenanceReport mismatchedProvenance = new ProvenanceReport(
                new ExchangeId("other-exchange"),
                ProvenanceOutcome.VERIFIED, ProvenanceOutcome.VERIFIED, ProvenanceOutcome.VERIFIED,
                "METHOD_1", "verifier-1", List.of("evidence-1"), List.of());

        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true,
                ignored -> validation,
                ignored -> mismatchedProvenance,
                ignored -> true,
                (env, scopedApproval, at) -> fail("Authorization must not run for mismatched provenance"));

        ExchangePreflightResult result = service.assess(envelope, approval, Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertFalse(result.authorizationAccepted());
        assertTrue(result.blockers().contains("PROVENANCE_REPORT_MISSING_OR_MISMATCHED"));
        assertTrue(result.blockers().contains("AUTHORIZATION_NOT_EVALUATED_PREREQUISITE_FAILED"));
    }
}
