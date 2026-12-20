package com.vvn01.ude.service;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.authorization.ScopedApproval;
import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.port.AuthorizationPolicyPort;
import com.vvn01.ude.port.ContractRegistry;
import com.vvn01.ude.port.ProvenanceAssessmentPort;
import com.vvn01.ude.port.SchemaValidationPort;
import com.vvn01.ude.provenance.ProvenanceOutcome;
import com.vvn01.ude.provenance.ProvenanceReport;
import com.vvn01.ude.validation.ValidationOutcome;
import com.vvn01.ude.validation.ValidationReport;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExchangePreflightServiceTest {
    private ExchangeEnvelope envelope() {
        return new ExchangeEnvelope("contract.sample", new ContractVersion("1.0.0"),
                new ExchangeId("ex-1"), "corr-1", "idem-1",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "producer", "consumer", "PURPOSE_TEST", "INTERNAL",
                "approval-ref", "payload-ref",
                new PayloadIntegrity("SHA-256", new byte[32], "CANONICAL_JSON_V1", Instant.EPOCH));
    }

    private ScopedApproval approval() {
        return new ScopedApproval("approval-ref", "human-1", "PURPOSE_TEST",
                envelope().payloadIntegrity().digestHex(),
                "consumer", "DATA_HANDOFF", Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
    }

    private ValidationReport validation() {
        return new ValidationReport(new ExchangeId("ex-1"), "run-1", ValidationOutcome.PASS,
                List.of(), "schema-validator", "1.0", Instant.EPOCH, "policy-1", "1.0.0");
    }

    private ProvenanceReport provenance(ProvenanceOutcome outcome) {
        return new ProvenanceReport(new ExchangeId("ex-1"), outcome, outcome, outcome,
                "METHOD_1", "verifier-1", List.of("evidence-1"), List.of());
    }

    private ExchangePreflightService service(
            ContractRegistry contracts, SchemaValidationPort schema,
            ProvenanceAssessmentPort provenance, AuthorizationPolicyPort authorization) {
        return new ExchangePreflightService(contracts, schema, provenance, ignored -> true, authorization);
    }


    @Test
    void defaultConstructorDeniesAuthorizationWhenNoPolicyProviderIsConfigured() {
        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                ignored -> true);

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertFalse(result.authorizationAccepted());
        assertTrue(result.blockers().contains("AUTHORIZATION_NOT_CONFIRMED"));
    }

    @Test
    void fullyVerifiedPreflightIsReadyButDoesNotDispatch() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> { });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertTrue(result.readyForHandoff());
        assertTrue(result.blockers().isEmpty());
    }

    @Test
    void unsupportedContractStopsBeforeCallingOtherPorts() {
        ExchangePreflightService service = service(
                (id, version) -> false,
                ignored -> fail("Schema validation must not run for unsupported contract"),
                ignored -> fail("Provenance assessment must not run for unsupported contract"),
                (env, approval, at) -> fail("Authorization must not run for unsupported contract"));

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertEquals(List.of("CONTRACT_UNSUPPORTED"), result.blockers());
    }

    @Test
    void incompleteProvenanceBlocksHandoffReadiness() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.INCOMPLETE),
                (env, approval, at) -> { });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("PROVENANCE_NOT_FULLY_VERIFIED"));
    }

    @Test
    void failedAuthorizationBlocksReadiness() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> { throw new IllegalStateException("denied"); });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("AUTHORIZATION_NOT_CONFIRMED"));
    }

    @Test
    void mismatchedValidationReportCannotBeAccepted() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> new ValidationReport(new ExchangeId("other-exchange"), "run-2",
                        ValidationOutcome.PASS, List.of(), "validator", "1.0",
                        Instant.EPOCH, "policy-1", "1.0.0"),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> { });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("VALIDATION_REPORT_MISSING_OR_MISMATCHED"));
    }
    @Test
    void expiredEnvelopeStopsBeforeValidationAndAuthorization() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> fail("Expired envelope must not be schema validated"),
                ignored -> fail("Expired envelope must not undergo provenance assessment"),
                (env, approval, at) -> fail("Expired envelope must not be authorized"));

        ExchangePreflightResult result = service.assess(
                envelope(), approval(), Instant.EPOCH.plusSeconds(300));

        assertTrue(result.contractSupported());
        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("EXCHANGE_EXPIRED"));
    }

    @Test
    void envelopeCannotBeUsedBeforeCreationTime() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> fail("Future envelope must not be schema validated"),
                ignored -> fail("Future envelope must not undergo provenance assessment"),
                (env, approval, at) -> fail("Future envelope must not be authorized"));

        ExchangePreflightResult result = service.assess(
                envelope(), approval(), Instant.EPOCH.minusSeconds(1));

        assertTrue(result.contractSupported());
        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("EXCHANGE_NOT_YET_EFFECTIVE"));
    }

    @Test
    void schemaValidatorExceptionFailsClosed() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> { throw new IllegalStateException("validator unavailable"); },
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> { });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("SCHEMA_VALIDATION_FAILED"));
    }

    @Test
    void provenanceAssessorExceptionFailsClosed() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> { throw new IllegalStateException("provenance service unavailable"); },
                (env, approval, at) -> { });

        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("PROVENANCE_ASSESSMENT_FAILED"));
    }
    @Test
    void mismatchedApprovalReferenceBlocksBeforePolicyEvaluation() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> fail("Policy must not evaluate a mismatched approval reference"));

        ScopedApproval mismatched = new ScopedApproval("different-approval", "human-1",
                "PURPOSE_TEST", "digest-1", "consumer", "DATA_HANDOFF",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
        ExchangePreflightResult result = service.assess(envelope(), mismatched, Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertFalse(result.authorizationAccepted());
        assertTrue(result.blockers().contains("AUTHORIZATION_REFERENCE_MISMATCH"));
    }

    @Test
    void missingApprovalBlocksBeforePolicyEvaluation() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> fail("Policy must not evaluate a missing approval"));

        ExchangePreflightResult result = service.assess(envelope(), null, Instant.EPOCH);

        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("AUTHORIZATION_REFERENCE_MISMATCH"));
    }


    @Test
    void contractRegistryExceptionFailsClosed() {
        ExchangePreflightService service = service(
                (id, version) -> { throw new IllegalStateException("registry unavailable"); },
                ignored -> fail("Schema validation must not run when contract registry is unavailable"),
                ignored -> fail("Provenance must not run when contract registry is unavailable"),
                (env, approval, at) -> fail("Authorization must not run when contract registry is unavailable"));
        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.contractSupported());
        assertEquals(List.of("CONTRACT_REGISTRY_UNAVAILABLE"), result.blockers());
    }

    @Test
    void approvalPayloadDigestMismatchBlocksBeforePolicyEvaluation() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> fail("Policy must not run for a payload digest mismatch"));
        ScopedApproval mismatched = new ScopedApproval("approval-ref", "human-1",
                "PURPOSE_TEST", "f".repeat(64), "consumer", "DATA_HANDOFF",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
        ExchangePreflightResult result = service.assess(envelope(), mismatched, Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.authorizationAccepted());
        assertTrue(result.blockers().contains("AUTHORIZATION_SCOPE_MISMATCH"));
    }

    @Test
    void approvalPurposeMismatchBlocksBeforePolicyEvaluation() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> fail("Policy must not run for a purpose mismatch"));
        ScopedApproval mismatched = new ScopedApproval("approval-ref", "human-1",
                "PURPOSE_OTHER", envelope().payloadIntegrity().digestHex(),
                "consumer", "DATA_HANDOFF", Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
        ExchangePreflightResult result = service.assess(envelope(), mismatched, Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("AUTHORIZATION_SCOPE_MISMATCH"));
    }

    @Test
    void approvalRecipientMismatchBlocksBeforePolicyEvaluation() {
        ExchangePreflightService service = service(
                (id, version) -> true,
                ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> fail("Policy must not run for a recipient mismatch"));
        ScopedApproval mismatched = new ScopedApproval("approval-ref", "human-1",
                "PURPOSE_TEST", envelope().payloadIntegrity().digestHex(),
                "other-consumer", "DATA_HANDOFF", Instant.EPOCH, Instant.EPOCH.plusSeconds(300),
                "policy-1", "approval-evidence-1", false);
        ExchangePreflightResult result = service.assess(envelope(), mismatched, Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertTrue(result.blockers().contains("AUTHORIZATION_SCOPE_MISMATCH"));
    }


    @Test
    void payloadDigestMismatchBlocksHandoffReadiness() {
        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true, ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                ignored -> false, (env, approval, at) -> { });
        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.payloadIntegrityVerified());
        assertTrue(result.blockers().contains("PAYLOAD_INTEGRITY_NOT_VERIFIED"));
    }

    @Test
    void payloadDigestVerifierExceptionFailsClosed() {
        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true, ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                ignored -> { throw new IllegalStateException("payload unavailable"); },
                (env, approval, at) -> { });
        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.payloadIntegrityVerified());
        assertTrue(result.blockers().contains("PAYLOAD_INTEGRITY_VERIFICATION_FAILED"));
    }

    @Test
    void compatibilityConstructorCannotReportReadyWithoutDigestVerifier() {
        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true, ignored -> validation(),
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                (env, approval, at) -> { });
        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.payloadIntegrityVerified());
        assertTrue(result.blockers().contains("PAYLOAD_INTEGRITY_NOT_VERIFIED"));
    }


    @Test
    void technicalPreflightFailurePreventsAuthorizationPolicyEvaluation() {
        ExchangePreflightService service = new ExchangePreflightService(
                (id, version) -> true,
                ignored -> { throw new IllegalStateException("schema unavailable"); },
                ignored -> provenance(ProvenanceOutcome.VERIFIED),
                ignored -> true,
                (env, approval, at) -> fail(
                        "Authorization policy must not run after technical preflight failure"));
        ExchangePreflightResult result = service.assess(envelope(), approval(), Instant.EPOCH);
        assertFalse(result.readyForHandoff());
        assertFalse(result.authorizationAccepted());
        assertTrue(result.blockers().contains("SCHEMA_VALIDATION_FAILED"));
        assertTrue(result.blockers().contains(
                "AUTHORIZATION_NOT_EVALUATED_PREREQUISITE_FAILED"));
    }


}
