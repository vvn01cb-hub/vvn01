package com.vvn01.ude.service;

import com.vvn01.ude.authorization.ScopedApproval;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.port.AuthorizationPolicyPort;
import com.vvn01.ude.port.ContractRegistry;
import com.vvn01.ude.port.ProvenanceAssessmentPort;
import com.vvn01.ude.port.PayloadIntegrityVerificationPort;
import com.vvn01.ude.port.SchemaValidationPort;
import com.vvn01.ude.provenance.ProvenanceReport;
import com.vvn01.ude.validation.ValidationOutcome;
import com.vvn01.ude.validation.ValidationReport;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Read-only orchestration of contract, schema, provenance and approval checks.
 * It never dispatches data, persists state, or creates an approval.
 */
public final class ExchangePreflightService {
    private final ContractRegistry contracts;
    private final SchemaValidationPort schemaValidator;
    private final ProvenanceAssessmentPort provenanceAssessor;
    private final PayloadIntegrityVerificationPort payloadIntegrityVerifier;
    private final AuthorizationPolicyPort authorizationPolicy;

    public ExchangePreflightService(
            ContractRegistry contracts,
            SchemaValidationPort schemaValidator,
            ProvenanceAssessmentPort provenanceAssessor,
            PayloadIntegrityVerificationPort payloadIntegrityVerifier,
            AuthorizationPolicyPort authorizationPolicy) {
        this.contracts = Objects.requireNonNull(contracts, "contracts");
        this.schemaValidator = Objects.requireNonNull(schemaValidator, "schemaValidator");
        this.provenanceAssessor = Objects.requireNonNull(provenanceAssessor, "provenanceAssessor");
        this.payloadIntegrityVerifier = Objects.requireNonNull(payloadIntegrityVerifier, "payloadIntegrityVerifier");
        this.authorizationPolicy = Objects.requireNonNull(authorizationPolicy, "authorizationPolicy");
    }

    /**
     * Safe default constructor. When no authorization policy provider is
     * supplied, authorization is denied by the built-in fail-closed adapter.
     */
    public ExchangePreflightService(
            ContractRegistry contracts,
            SchemaValidationPort schemaValidator,
            ProvenanceAssessmentPort provenanceAssessor,
            PayloadIntegrityVerificationPort payloadIntegrityVerifier) {
        this(contracts, schemaValidator, provenanceAssessor, payloadIntegrityVerifier,
                new com.vvn01.ude.authorization.DenyAllAuthorizationPolicyAdapter());
    }

    /**
     * Compatibility constructor that deliberately denies readiness when no
     * payload verifier is configured. Use the five-argument constructor for
     * a production preflight.
     */
    @Deprecated
    public ExchangePreflightService(
            ContractRegistry contracts,
            SchemaValidationPort schemaValidator,
            ProvenanceAssessmentPort provenanceAssessor,
            AuthorizationPolicyPort authorizationPolicy) {
        this(contracts, schemaValidator, provenanceAssessor, ignored -> false, authorizationPolicy);
    }

    public ExchangePreflightResult assess(
            ExchangeEnvelope envelope, ScopedApproval approval, Instant evaluatedAt) {
        Objects.requireNonNull(envelope, "envelope");
        Objects.requireNonNull(evaluatedAt, "evaluatedAt");
        List<String> blockers = new ArrayList<>();

        final boolean contractSupported;
        try {
            contractSupported = contracts.supports(envelope.contractId(), envelope.schemaVersion());
        } catch (RuntimeException exception) {
            blockers.add("CONTRACT_REGISTRY_UNAVAILABLE");
            return new ExchangePreflightResult(false, null, null, false, false, blockers);
        }
        if (!contractSupported) {
            blockers.add("CONTRACT_UNSUPPORTED");
            return new ExchangePreflightResult(false, null, null, false, false, blockers);
        }
        if (evaluatedAt.isBefore(envelope.createdAt())) {
            blockers.add("EXCHANGE_NOT_YET_EFFECTIVE");
            return new ExchangePreflightResult(true, null, null, false, false, blockers);
        }
        if (!evaluatedAt.isBefore(envelope.expiresAt())) {
            blockers.add("EXCHANGE_EXPIRED");
            return new ExchangePreflightResult(true, null, null, false, false, blockers);
        }

        ValidationReport validation = null;
        try {
            validation = schemaValidator.validate(envelope);
            if (validation == null || !envelope.exchangeId().equals(validation.exchangeId())) {
                blockers.add("VALIDATION_REPORT_MISSING_OR_MISMATCHED");
            } else if (validation.outcome() != ValidationOutcome.PASS) {
                blockers.add("SCHEMA_VALIDATION_NOT_PASSED");
            }
        } catch (RuntimeException exception) {
            blockers.add("SCHEMA_VALIDATION_FAILED");
        }

        ProvenanceReport provenance = null;
        try {
            provenance = provenanceAssessor.assess(envelope);
            if (provenance == null || !envelope.exchangeId().equals(provenance.exchangeId())) {
                blockers.add("PROVENANCE_REPORT_MISSING_OR_MISMATCHED");
            } else if (provenance.sourceVerification()
                            != com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED
                    || provenance.chainCompleteness()
                            != com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED
                    || provenance.integrity()
                            != com.vvn01.ude.provenance.ProvenanceOutcome.VERIFIED) {
                blockers.add("PROVENANCE_NOT_FULLY_VERIFIED");
            }
        } catch (RuntimeException exception) {
            blockers.add("PROVENANCE_ASSESSMENT_FAILED");
        }


        boolean payloadIntegrityVerified = false;
        try {
            payloadIntegrityVerified = payloadIntegrityVerifier.verify(envelope);
            if (!payloadIntegrityVerified) {
                blockers.add("PAYLOAD_INTEGRITY_NOT_VERIFIED");
            }
        } catch (RuntimeException exception) {
            blockers.add("PAYLOAD_INTEGRITY_VERIFICATION_FAILED");
        }

        boolean authorized = false;
        if (approval == null || !envelope.authorizationRef().equals(approval.approvalId())) {
            blockers.add("AUTHORIZATION_REFERENCE_MISMATCH");
        } else {
            try {
                approval.assertMatchesExchange(envelope, evaluatedAt);
            } catch (RuntimeException exception) {
                blockers.add("AUTHORIZATION_SCOPE_MISMATCH");
            }
            if (!blockers.contains("AUTHORIZATION_SCOPE_MISMATCH")) {
                if (!blockers.isEmpty()) {
                    blockers.add("AUTHORIZATION_NOT_EVALUATED_PREREQUISITE_FAILED");
                } else {
                    try {
                        authorizationPolicy.assertAuthorized(envelope, approval, evaluatedAt);
                        authorized = true;
                    } catch (RuntimeException exception) {
                        blockers.add("AUTHORIZATION_NOT_CONFIRMED");
                    }
                }
            }
        }

        return new ExchangePreflightResult(
                true, validation, provenance, payloadIntegrityVerified, authorized, blockers);
    }
}
