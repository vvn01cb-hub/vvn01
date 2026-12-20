package com.vvn01.ude.quarantine;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class QuarantineTransitionPolicyTest {
    private final QuarantineTransitionPolicy policy = new QuarantineTransitionPolicy();

    @Test
    void releaseRequiresReviewAndExplicitApprovalEvidence() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.RELEASED, Instant.EPOCH,
                "reviewer", "RELEASE_APPROVED_CASE_1", "evidence-1"));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.UNDER_REVIEW, QuarantineState.RELEASED, Instant.EPOCH,
                "reviewer", "RELEASE_REQUESTED_CASE_1", "evidence-1"));
        assertDoesNotThrow(() -> policy.validate(
                QuarantineState.UNDER_REVIEW, QuarantineState.RELEASED, Instant.EPOCH,
                "reviewer", "RELEASE_APPROVED_CASE_1", "evidence-1"));
    }

    @Test
    void terminalStatesCannotBeReopened() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.RELEASED, QuarantineState.UNDER_REVIEW, Instant.EPOCH,
                "reviewer", "REVIEW_REOPENED", "evidence-2"));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.REJECTED, QuarantineState.RELEASED, Instant.EPOCH,
                "reviewer", "RELEASE_APPROVED_CASE_1", "evidence-3"));
    }

    @Test
    void expiryRequiresRetentionEvidence() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.EXPIRED, Instant.EPOCH,
                "system", "TIMEOUT", "evidence-4"));
        assertDoesNotThrow(() -> policy.validate(
                QuarantineState.OPEN, QuarantineState.EXPIRED, Instant.EPOCH,
                "system", "RETENTION_EXPIRED_POLICY_1", "evidence-4"));
    }

    @Test
    void everyTransitionRequiresActorTimeReasonAndEvidence() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.UNDER_REVIEW, null,
                "reviewer", "REVIEW_STARTED", "evidence-5"));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.UNDER_REVIEW, Instant.EPOCH,
                " ", "REVIEW_STARTED", "evidence-5"));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.UNDER_REVIEW, Instant.EPOCH,
                "reviewer", "REVIEW_STARTED", " "));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                QuarantineState.OPEN, QuarantineState.UNDER_REVIEW, Instant.EPOCH,
                "reviewer", " ", "evidence-5"));
    }
}
