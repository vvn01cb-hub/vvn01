package com.vvn01.ude.trust;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TrustTransitionPolicyTest {
    private final TrustTransitionPolicy policy = new TrustTransitionPolicy();

    @Test
    void requiresEvidenceCodeForSourceVerification() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, "validator",
                "UNVERIFIED", "evidence-1", Instant.EPOCH));
        assertDoesNotThrow(() -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, "validator",
                "SOURCE_CHECK_PASSED", "evidence-1", Instant.EPOCH));
    }

    @Test
    void rejectedStateIsTerminal() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.REJECTED, TrustState.SOURCE_VERIFIED, "reviewer",
                "SOURCE_CHECK_PASSED", "evidence-2", Instant.EPOCH));
    }

    @Test
    void everyTrustTransitionRequiresActorTimeReasonAndEvidence() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, "validator",
                "SOURCE_CHECK_PASSED", "evidence-3", null));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, " ",
                "SOURCE_CHECK_PASSED", "evidence-3", Instant.EPOCH));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, "validator",
                " ", "evidence-3", Instant.EPOCH));
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                TrustState.UNKNOWN, TrustState.SOURCE_VERIFIED, "validator",
                "SOURCE_CHECK_PASSED", " ", Instant.EPOCH));
    }
}
