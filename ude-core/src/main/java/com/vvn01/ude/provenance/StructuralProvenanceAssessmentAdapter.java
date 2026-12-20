package com.vvn01.ude.provenance;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.port.ProvenanceAssessmentPort;
import com.vvn01.ude.port.ProvenanceMetadataResolverPort;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Fail-closed structural assessment adapter.
 *
 * <p>This adapter can detect missing or malformed provenance metadata but
 * cannot authenticate sources, prove custody, verify transformations or
 * establish payload integrity. It therefore never emits VERIFIED.</p>
 */
public final class StructuralProvenanceAssessmentAdapter implements ProvenanceAssessmentPort {
    private static final String METHOD = "STRUCTURAL_METADATA_ONLY";
    private static final String VERSION = "1.0.0";
    private static final List<String> LIMITATIONS = List.of(
            "SOURCE_AUTHENTICITY_NOT_VERIFIED",
            "CUSTODY_NOT_VERIFIED",
            "TRANSFORMATION_EXECUTION_NOT_VERIFIED",
            "PAYLOAD_INTEGRITY_REQUIRES_SEPARATE_VERIFIER",
            "STRUCTURAL_VALIDITY_IS_NOT_FACTUAL_TRUTH");

    private final ProvenanceMetadataResolverPort resolver;
    private final ProvenanceStructureValidator validator;

    public StructuralProvenanceAssessmentAdapter(
            ProvenanceMetadataResolverPort resolver,
            ProvenanceStructureValidator validator) {
        this.resolver = Objects.requireNonNull(resolver, "resolver");
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    @Override
    public ProvenanceReport assess(ExchangeEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        try {
            Optional<BoundProvenanceMetadata> resolved =
                    resolver.findByExchangeId(envelope.exchangeId());
            if (resolved == null || resolved.isEmpty()) {
                return incomplete(envelope, "PROVENANCE_METADATA_UNAVAILABLE");
            }
            BoundProvenanceMetadata bound = resolved.get();
            if (!envelope.exchangeId().equals(bound.exchangeId())) {
                return incomplete(envelope, "PROVENANCE_EXCHANGE_BINDING_MISMATCH");
            }

            ProvenanceStructureAssessment structure = validator.assess(bound.metadata());
            ProvenanceOutcome chain = structure.structurallyComplete()
                    ? ProvenanceOutcome.NOT_VERIFIED : ProvenanceOutcome.INCOMPLETE;
            List<String> limitations = new java.util.ArrayList<>(LIMITATIONS);
            if (!structure.issues().isEmpty()) {
                limitations.addAll(structure.issues());
            }
            return new ProvenanceReport(
                    envelope.exchangeId(),
                    ProvenanceOutcome.NOT_VERIFIED,
                    chain,
                    ProvenanceOutcome.NOT_VERIFIED,
                    METHOD,
                    VERSION,
                    List.of(),
                    limitations);
        } catch (RuntimeException exception) {
            return incomplete(envelope, "PROVENANCE_METADATA_RESOLUTION_FAILED");
        }
    }

    private ProvenanceReport incomplete(ExchangeEnvelope envelope, String reason) {
        return new ProvenanceReport(
                envelope.exchangeId(),
                ProvenanceOutcome.INCOMPLETE,
                ProvenanceOutcome.INCOMPLETE,
                ProvenanceOutcome.INCOMPLETE,
                METHOD,
                VERSION,
                List.of(),
                List.of(reason, "NO_PROVENANCE_DIMENSION_IS_AUTHENTICATED"));
    }
}
