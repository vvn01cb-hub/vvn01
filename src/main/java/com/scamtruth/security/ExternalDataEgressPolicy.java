package com.scamtruth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Default-deny policy gate for any future external AI/API/third-party data egress.
 * Callers must pass only an explicitly minimized payload; this gate does not sanitize data.
 */
@Service
public class ExternalDataEgressPolicy {
    private final Set<String> approvedEndpointIds;

    public ExternalDataEgressPolicy(
            @Value("${scamtruth.egress.approved-endpoints:}") String configuredEndpoints) {
        this.approvedEndpointIds = configuredEndpoints == null || configuredEndpoints.isBlank()
                ? Set.of()
                : configuredEndpoints.lines()
                    .flatMap(line -> java.util.Arrays.stream(line.split(",")))
                    .map(String::trim)
                    .filter(value -> !value.isBlank())
                    .collect(Collectors.toUnmodifiableSet());
    }

    public EgressDecision evaluate(EgressRequest request) {
        if (request == null) return EgressDecision.deny("MISSING_REQUEST");
        if (request.endpointId() == null || request.endpointId().isBlank()
                || !approvedEndpointIds.contains(request.endpointId())) {
            return EgressDecision.deny("ENDPOINT_NOT_ALLOWLISTED");
        }
        if (request.purpose() == null || request.purpose().isBlank()) {
            return EgressDecision.deny("PURPOSE_REQUIRED");
        }
        if (!request.payloadSanitized()) {
            return EgressDecision.deny("UNSANITIZED_PAYLOAD");
        }
        if (request.containsRawAttachment()) {
            return EgressDecision.deny("RAW_ATTACHMENT_FORBIDDEN");
        }
        if (request.classification() == null
                || request.classification() == DataClassification.RESTRICTED
                || request.classification() == DataClassification.CONFIDENTIAL) {
            return EgressDecision.deny("CLASSIFICATION_NOT_APPROVED");
        }
        return EgressDecision.allow();
    }

    public enum DataClassification {
        PUBLIC, DEIDENTIFIED, CONFIDENTIAL, RESTRICTED
    }

    public record EgressRequest(
            String endpointId,
            String purpose,
            DataClassification classification,
            boolean payloadSanitized,
            boolean containsRawAttachment) {}

    public record EgressDecision(boolean allowed, String reasonCode) {
        static EgressDecision allow() { return new EgressDecision(true, "APPROVED"); }
        static EgressDecision deny(String reason) { return new EgressDecision(false, reason); }
    }
}
