package com.vvn01.ude.port;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.handoff.HandoffReceipt;

/** External transport boundary. Implementations must enforce idempotency and return verifiable receipt evidence. */
public interface HandoffGateway {
    HandoffReceipt dispatch(ExchangeEnvelope envelope);
}
