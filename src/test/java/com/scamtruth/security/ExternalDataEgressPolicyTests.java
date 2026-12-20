package com.scamtruth.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalDataEgressPolicyTests {
    @Test
    void deniesAllEndpointsWhenAllowlistIsEmpty() {
        var policy = new ExternalDataEgressPolicy("");
        var result = policy.evaluate(new ExternalDataEgressPolicy.EgressRequest(
                "external-ai", "case summarization",
                ExternalDataEgressPolicy.DataClassification.DEIDENTIFIED, true, false));
        assertThat(result.allowed()).isFalse();
        assertThat(result.reasonCode()).isEqualTo("ENDPOINT_NOT_ALLOWLISTED");
    }

    @Test
    void allowsOnlySanitizedDeidentifiedPayloadToApprovedEndpoint() {
        var policy = new ExternalDataEgressPolicy("approved-ai\n");
        var result = policy.evaluate(new ExternalDataEgressPolicy.EgressRequest(
                "approved-ai", "approved summarization",
                ExternalDataEgressPolicy.DataClassification.DEIDENTIFIED, true, false));
        assertThat(result.allowed()).isTrue();
    }

    @Test
    void deniesUnsanitizedOrRawAttachmentPayloads() {
        var policy = new ExternalDataEgressPolicy("approved-ai");
        var unsanitized = policy.evaluate(new ExternalDataEgressPolicy.EgressRequest(
                "approved-ai", "analysis", ExternalDataEgressPolicy.DataClassification.DEIDENTIFIED, false, false));
        var attachment = policy.evaluate(new ExternalDataEgressPolicy.EgressRequest(
                "approved-ai", "analysis", ExternalDataEgressPolicy.DataClassification.DEIDENTIFIED, true, true));
        assertThat(unsanitized.allowed()).isFalse();
        assertThat(unsanitized.reasonCode()).isEqualTo("UNSANITIZED_PAYLOAD");
        assertThat(attachment.allowed()).isFalse();
        assertThat(attachment.reasonCode()).isEqualTo("RAW_ATTACHMENT_FORBIDDEN");
    }

    @Test
    void deniesConfidentialAndRestrictedClassifications() {
        var policy = new ExternalDataEgressPolicy("approved-ai");
        for (var classification : new ExternalDataEgressPolicy.DataClassification[] {
                ExternalDataEgressPolicy.DataClassification.CONFIDENTIAL,
                ExternalDataEgressPolicy.DataClassification.RESTRICTED }) {
            var result = policy.evaluate(new ExternalDataEgressPolicy.EgressRequest(
                    "approved-ai", "analysis", classification, true, false));
            assertThat(result.allowed()).isFalse();
            assertThat(result.reasonCode()).isEqualTo("CLASSIFICATION_NOT_APPROVED");
        }
    }
}
