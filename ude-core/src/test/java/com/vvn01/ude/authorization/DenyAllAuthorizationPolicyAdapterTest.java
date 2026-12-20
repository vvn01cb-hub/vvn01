package com.vvn01.ude.authorization;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class DenyAllAuthorizationPolicyAdapterTest {
    private final DenyAllAuthorizationPolicyAdapter adapter =
            new DenyAllAuthorizationPolicyAdapter();

    @Test
    void alwaysDeniesWhenNoTrustedProviderIsConfigured() {
        DomainException exception = assertThrows(DomainException.class,
                () -> adapter.assertAuthorized(null, null, Instant.EPOCH));
        assertEquals(DenyAllAuthorizationPolicyAdapter.DENIAL_CODE, exception.code());
    }

    @Test
    void neverTreatsApprovalPresenceAsAuthorization() {
        ScopedApproval approval = new ScopedApproval(
                "approval-1", "human-1", "purpose-1", "digest-1", "recipient-1",
                "ACTION-1", Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2027-01-01T00:00:00Z"), "policy-1", "evidence-1", false);
        DomainException exception = assertThrows(DomainException.class,
                () -> adapter.assertAuthorized(null, approval, Instant.parse("2026-06-01T00:00:00Z")));
        assertEquals(DenyAllAuthorizationPolicyAdapter.DENIAL_CODE, exception.code());
    }
}
