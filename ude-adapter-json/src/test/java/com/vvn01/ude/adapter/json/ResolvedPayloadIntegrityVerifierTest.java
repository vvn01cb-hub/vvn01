package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.port.CanonicalizationPort;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ResolvedPayloadIntegrityVerifierTest {
    private static final String PROFILE = "CANONICAL_JSON_V1";

    private ExchangeEnvelope envelope(byte[] payload) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(payload);
        return new ExchangeEnvelope("contract.sample", new ContractVersion("1.0.0"),
                new ExchangeId("exchange-1"), "corr-1", "idem-1",
                Instant.EPOCH, Instant.EPOCH.plusSeconds(60), "producer", "consumer",
                "PURPOSE_TEST", "INTERNAL", "approval-1", "payload-ref",
                new PayloadIntegrity("SHA-256", digest, PROFILE, Instant.EPOCH));
    }

    private CanonicalizationPort identityCanonicalizer(String profile) {
        return new CanonicalizationPort() {
            @Override public String profileId() { return profile; }
            @Override public byte[] canonicalize(byte[] bytes) { return bytes; }
        };
    }

    @Test
    void resolvesBytesForExactEnvelopeAndVerifiesDigest() throws Exception {
        byte[] payload = "{\"value\":1}".getBytes(StandardCharsets.UTF_8);
        ExchangeEnvelope envelope = envelope(payload);
        ResolvedPayloadIntegrityVerifier verifier = new ResolvedPayloadIntegrityVerifier(
                requested -> {
                    assertEquals(envelope.exchangeId(), requested.exchangeId());
                    assertEquals("payload-ref", requested.payloadReference());
                    return Optional.of(payload);
                }, identityCanonicalizer(PROFILE), new PayloadDigestVerifier());

        assertTrue(verifier.verify(envelope));
    }

    @Test
    void missingPayloadFailsClosed() throws Exception {
        ResolvedPayloadIntegrityVerifier verifier = new ResolvedPayloadIntegrityVerifier(
                ignored -> Optional.empty(), identityCanonicalizer(PROFILE),
                new PayloadDigestVerifier());
        assertFalse(verifier.verify(envelope("expected".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void tamperedPayloadFailsDigestCheck() throws Exception {
        byte[] expected = "expected".getBytes(StandardCharsets.UTF_8);
        byte[] tampered = "tampered".getBytes(StandardCharsets.UTF_8);
        ResolvedPayloadIntegrityVerifier verifier = new ResolvedPayloadIntegrityVerifier(
                ignored -> Optional.of(tampered), identityCanonicalizer(PROFILE),
                new PayloadDigestVerifier());
        assertFalse(verifier.verify(envelope(expected)));
    }

    @Test
    void mismatchedCanonicalizationProfileFailsClosedBeforeResolution() throws Exception {
        ResolvedPayloadIntegrityVerifier verifier = new ResolvedPayloadIntegrityVerifier(
                ignored -> fail("Payload must not be resolved with an unsupported profile"),
                identityCanonicalizer("CANONICAL_JSON_V2"), new PayloadDigestVerifier());
        assertFalse(verifier.verify(envelope("payload".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void resolverFailureIsPropagatedForPreflightFailClosedHandling() throws Exception {
        ResolvedPayloadIntegrityVerifier verifier = new ResolvedPayloadIntegrityVerifier(
                ignored -> { throw new IllegalStateException("storage unavailable"); },
                identityCanonicalizer(PROFILE), new PayloadDigestVerifier());
        assertThrows(IllegalStateException.class,
                () -> verifier.verify(envelope("payload".getBytes(StandardCharsets.UTF_8))));
    }
}
