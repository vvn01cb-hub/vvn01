package com.vvn01.ude.port;

import com.vvn01.ude.contract.ExchangeEnvelope;
import java.util.Optional;

/**
 * Resolves the actual payload bytes referenced by an exchange.
 *
 * <p>Implementations must enforce access control and exact reference binding.
 * Returned bytes are untrusted and must be verified against the envelope
 * digest; successful retrieval alone is not an integrity result.</p>
 */
public interface PayloadBytesResolverPort {
    /** Empty means payload bytes are unavailable; callers must fail closed. */
    Optional<byte[]> findPayloadBytes(ExchangeEnvelope envelope);
}
