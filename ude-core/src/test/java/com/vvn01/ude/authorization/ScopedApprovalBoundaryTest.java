package com.vvn01.ude.authorization;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ScopedApprovalBoundaryTest {
    private ScopedApproval approval(boolean revoked) {
        return new ScopedApproval(
                "approval-1", "human-1", "PURPOSE_CASE_REVIEW", "sha256:abc",
                "vvn01", "ANALYSIS_HANDOFF",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(60),
                "policy-1", "approval-evidence-1", revoked);
    }

    @Test
    void approvalIsEffectiveAtStartButNotAtExpiry() {
        ScopedApproval value = approval(false);
        assertTrue(value.isValidAt(Instant.EPOCH));
        assertTrue(value.isValidAt(Instant.EPOCH.plusSeconds(59)));
        assertFalse(value.isValidAt(Instant.EPOCH.plusSeconds(60)));
        assertFalse(value.isValidAt(Instant.EPOCH.minusSeconds(1)));
    }

    @Test
    void revokedApprovalCannotBeUsed() {
        assertFalse(approval(true).isValidAt(Instant.EPOCH.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () ->
                approval(true).assertMatches("PURPOSE_CASE_REVIEW", "sha256:abc",
                        "vvn01", "ANALYSIS_HANDOFF", Instant.EPOCH.plusSeconds(1)));
    }

    @Test
    void everyScopeDimensionMustMatchExactly() {
        ScopedApproval value = approval(false);
        assertDoesNotThrow(() -> value.assertMatches("PURPOSE_CASE_REVIEW", "sha256:abc",
                "vvn01", "ANALYSIS_HANDOFF", Instant.EPOCH.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> value.assertMatches(
                "PURPOSE_OTHER", "sha256:abc", "vvn01", "ANALYSIS_HANDOFF",
                Instant.EPOCH.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> value.assertMatches(
                "PURPOSE_CASE_REVIEW", "sha256:other", "vvn01", "ANALYSIS_HANDOFF",
                Instant.EPOCH.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> value.assertMatches(
                "PURPOSE_CASE_REVIEW", "sha256:abc", "other-system", "ANALYSIS_HANDOFF",
                Instant.EPOCH.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> value.assertMatches(
                "PURPOSE_CASE_REVIEW", "sha256:abc", "vvn01", "EXECUTE_EXTERNAL_ACTION",
                Instant.EPOCH.plusSeconds(1)));
    }
}
