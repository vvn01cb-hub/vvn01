package com.vvn01.ude.authorization;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ScopedApprovalTest {
    private ScopedApproval approval(boolean revoked) {
        return new ScopedApproval("a-1", "human-1", "fraud-review", "digest-1",
                "vvn01", "ANALYZE", Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"), "policy-1", "evidence-1", revoked);
    }

    @Test
    void acceptsOnlyExactUnexpiredScope() {
        assertDoesNotThrow(() -> approval(false).assertMatches("fraud-review", "digest-1",
                "vvn01", "ANALYZE", Instant.parse("2026-06-01T00:00:00Z")));
        assertThrows(IllegalArgumentException.class, () -> approval(false).assertMatches(
                "fraud-review", "different-digest", "vvn01", "ANALYZE",
                Instant.parse("2026-06-01T00:00:00Z")));
    }

    @Test
    void rejectsRevokedApproval() {
        assertThrows(IllegalArgumentException.class, () -> approval(true).assertMatches(
                "fraud-review", "digest-1", "vvn01", "ANALYZE",
                Instant.parse("2026-06-01T00:00:00Z")));
    }
}
