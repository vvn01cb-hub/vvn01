package com.vvn01.ude.authorization;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.contract.ExchangeEnvelope;
import java.time.Instant;

/** Human approval bound to an exact payload, purpose, recipient and action scope. */
public record ScopedApproval(
        String approvalId,
        String approvingHumanId,
        String purposeCode,
        String payloadDigest,
        String recipientSystemId,
        String actionClass,
        Instant approvedAt,
        Instant expiresAt,
        String policyVersion,
        String approvalEvidenceReference,
        boolean revoked) {

    public ScopedApproval {
        require(approvalId, "approvalId");
        require(approvingHumanId, "approvingHumanId");
        require(purposeCode, "purposeCode");
        require(payloadDigest, "payloadDigest");
        require(recipientSystemId, "recipientSystemId");
        require(actionClass, "actionClass");
        if (approvedAt == null || expiresAt == null || !expiresAt.isAfter(approvedAt)) {
            throw new DomainException("UDE-DOM-002", "Approval expiry must follow approval time");
        }
        require(policyVersion, "policyVersion");
        require(approvalEvidenceReference, "approvalEvidenceReference");
    }

    public boolean isValidAt(Instant now) {
        return !revoked && now != null && !now.isBefore(approvedAt) && now.isBefore(expiresAt);
    }

    public void assertMatches(String purpose, String digest, String recipient, String action,
                              Instant now) {
        if (!isValidAt(now)) {
            throw new DomainException("UDE-DOM-008", "Approval is expired, revoked or not yet effective");
        }
        if (!purposeCode.equals(purpose) || !payloadDigest.equals(digest)
                || !recipientSystemId.equals(recipient) || !actionClass.equals(action)) {
            throw new DomainException("UDE-DOM-007", "Approval scope does not match requested handoff");
        }
    }

    /**
     * Checks the approval dimensions directly derivable from an exchange envelope.
     * Action-class and policy-specific constraints remain the policy adapter's duty.
     */
    public void assertMatchesExchange(ExchangeEnvelope envelope, Instant now) {
        if (envelope == null || !isValidAt(now)) {
            throw new DomainException("UDE-DOM-008",
                    "Approval is missing, expired, revoked or not yet effective");
        }
        if (!purposeCode.equals(envelope.purposeCode())
                || !payloadDigest.equals(envelope.payloadIntegrity().digestHex())
                || !recipientSystemId.equals(envelope.consumerSystemId())) {
            throw new DomainException("UDE-DOM-007",
                    "Approval purpose, payload digest or recipient does not match exchange");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-001", field + " is required and bounded");
        }
    }
}
