package com.vvn01.ude.adapter.json;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.port.CanonicalizationPort;
import com.vvn01.ude.port.PayloadBytesResolverPort;
import com.vvn01.ude.port.PayloadIntegrityVerificationPort;
import java.util.Objects;
import java.util.Optional;

/**
 * Verifies payload bytes retrieved for the exact exchange envelope.
 *
 * <p>This adapter performs digest verification only. It does not authenticate
 * the producer, establish source provenance or prove factual correctness.</p>
 */
public final class ResolvedPayloadIntegrityVerifier implements PayloadIntegrityVerificationPort {
    private final PayloadBytesResolverPort payloadResolver;
    private final CanonicalizationPort canonicalizer;
    private final PayloadDigestVerifier digestVerifier;

    public ResolvedPayloadIntegrityVerifier(
            PayloadBytesResolverPort payloadResolver,
            CanonicalizationPort canonicalizer,
            PayloadDigestVerifier digestVerifier) {
        this.payloadResolver = Objects.requireNonNull(payloadResolver, "payloadResolver");
        this.canonicalizer = Objects.requireNonNull(canonicalizer, "canonicalizer");
        this.digestVerifier = Objects.requireNonNull(digestVerifier, "digestVerifier");
    }

    @Override
    public boolean verify(ExchangeEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        if (!envelope.payloadIntegrity().canonicalizationProfile()
                .equals(canonicalizer.profileId())) {
            return false;
        }
        Optional<byte[]> resolved = payloadResolver.findPayloadBytes(envelope);
        if (resolved == null || resolved.isEmpty()) {
            return false;
        }
        byte[] payload = resolved.get();
        if (payload == null || payload.length == 0) {
            return false;
        }
        return digestVerifier.verifyPayload(payload, envelope.payloadIntegrity(), canonicalizer);
    }
}
