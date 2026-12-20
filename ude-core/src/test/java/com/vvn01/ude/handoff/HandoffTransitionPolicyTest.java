package com.vvn01.ude.handoff;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HandoffTransitionPolicyTest {
    private final HandoffTransitionPolicy policy = new HandoffTransitionPolicy();

    @Test
    void requiresGatewayEvidenceForDispatch() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                HandoffState.DISPATCH_PENDING, HandoffState.DISPATCHED, Instant.EPOCH,
                "gateway", "USER_SAID_SENT", "receipt-ref"));
        assertDoesNotThrow(() -> policy.validate(
                HandoffState.DISPATCH_PENDING, HandoffState.DISPATCHED, Instant.EPOCH,
                "gateway", "GATEWAY_DISPATCH_CONFIRMED", "gateway-event-1"));
    }

    @Test
    void receiptCannotSkipDispatch() {
        assertThrows(IllegalArgumentException.class, () -> policy.validate(
                HandoffState.DISPATCH_PENDING, HandoffState.RECEIPT_CONFIRMED, Instant.EPOCH,
                "recipient", "RECIPIENT_RECEIPT_CONFIRMED", "receipt-1"));
    }
}
