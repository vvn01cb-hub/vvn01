package com.vvn01.ude.authorization;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.port.AuthorizationPolicyPort;
import java.time.Instant;

/**
 * Safe default for deployments without a configured authorization provider.
 *
 * This adapter never grants authorization. It intentionally rejects every
 * request until a separately reviewed identity, approval-evidence and policy
 * adapter is configured by the application composition root.
 */
public final class DenyAllAuthorizationPolicyAdapter implements AuthorizationPolicyPort {
    public static final String DENIAL_CODE = "UDE-AUTH-UNCONFIGURED";

    @Override
    public void assertAuthorized(
            ExchangeEnvelope envelope, ScopedApproval approval, Instant evaluatedAt) {
        throw new DomainException(
                DENIAL_CODE,
                "No trusted authorization policy provider is configured; handoff remains blocked");
    }
}
