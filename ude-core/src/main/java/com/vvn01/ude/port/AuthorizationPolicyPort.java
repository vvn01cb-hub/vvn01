package com.vvn01.ude.port;

import com.vvn01.ude.authorization.ScopedApproval;
import com.vvn01.ude.contract.ExchangeEnvelope;
import java.time.Instant;

/** Policy decision boundary; an approval is checked, never minted, by this port. */
public interface AuthorizationPolicyPort {
    void assertAuthorized(ExchangeEnvelope envelope, ScopedApproval approval, Instant evaluatedAt);
}
