package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.time.Instant;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class ExchangeEnvelopeJsonCodecTest {
    private final ExchangeEnvelopeJsonCodec codec = new ExchangeEnvelopeJsonCodec();

    private ExchangeEnvelope sample() {
        Instant created = Instant.parse("2026-12-20T00:00:00Z");
        return new ExchangeEnvelope(
                "example.exchange", new ContractVersion("1.0.0"),
                new ExchangeId("EXAMPLE-1"), "corr-1", "idem-1",
                created, created.plusSeconds(3600), "system-a", "system-b",
                "EXAMPLE_PURPOSE", "INTERNAL", "approval-ref", "opaque:payload",
                new PayloadIntegrity("SHA-256", new byte[32],
                        "CANONICAL_JSON_V1", created));
    }

    @Test
    void roundTripsDomainEnvelope() {
        ExchangeEnvelope original = sample();
        ExchangeEnvelope decoded = codec.decode(codec.encode(original));
        assertEquals(codec.encode(original), codec.encode(decoded));
        assertEquals(original.payloadIntegrity().digestHex(),
                decoded.payloadIntegrity().digestHex());
    }

    @Test
    void rejectsDuplicateJsonKeys() {
        String json = codec.encode(sample()).replace(
                "\"contractId\":\"example.exchange\"",
                "\"contractId\":\"example.exchange\",\"contractId\":\"attacker\"");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsUnknownFields() {
        String json = codec.encode(sample()).replace(
                "\"contractId\":\"example.exchange\"",
                "\"contractId\":\"example.exchange\",\"unexpected\":true");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsTimestampWithoutExplicitOffset() {
        String json = codec.encode(sample()).replace(
                "2026-12-20T00:00:00Z", "2026-12-20T00:00:00");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsMalformedDigestLength() {
        String json = codec.encode(sample()).replace("0".repeat(64), "0".repeat(63));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }
    @Test
    void rejectsOversizedJsonDocument() {
        assertThrows(IllegalArgumentException.class,
                () -> codec.decode("x".repeat(1_048_577)));
    }

    @Test
    void rejectsInvalidOffsetEvenWhenOffsetIsPresent() {
        String json = codec.encode(sample()).replace(
                "2026-12-20T00:00:00Z", "2026-12-20T00:00:00+99:99");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsMissingRequiredFieldThroughSchemaValidation() {
        String json = codec.encode(sample()).replace("\"correlationId\":\"corr-1\",", "");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsInvalidSemanticVersionThroughSchemaValidation() {
        String json = codec.encode(sample()).replace(
                "\"schemaVersion\":\"1.0.0\"", "\"schemaVersion\":\"v1\"");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsUnsupportedDigestAlgorithmThroughSchemaValidation() {
        String json = codec.encode(sample()).replace(
                "\"algorithm\":\"SHA-256\"", "\"algorithm\":\"MD5\"");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsTrailingJsonTokens() {
        String json = codec.encode(sample()) + " {}";
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsSameProducerAndConsumerThroughDomainInvariant() {
        String json = codec.encode(sample()).replace(
                "\"consumerSystemId\":\"system-b\"",
                "\"consumerSystemId\":\"system-a\"");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test
    void rejectsExpiryNotAfterCreationThroughDomainInvariant() {
        String json = codec.encode(sample()).replace(
                "\"expiresAt\":\"2026-12-20T01:00:00Z\"",
                "\"expiresAt\":\"2026-12-20T00:00:00Z\"");
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    private String fixture(String name) throws IOException {
        try (var input = getClass().getResourceAsStream("/wire/v1/" + name)) {
            assertNotNull(input, "Missing fixture: " + name);
            return new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    @Test
    void acceptsValidVersionedWireFixture() throws IOException {
        assertNotNull(codec.decode(fixture("valid-envelope.json")));
    }

    @Test
    void rejectsInvalidVersionedWireFixtures() throws IOException {
        String[] invalidFixtures = {
                "invalid-missing-required-field.json",
                "invalid-unknown-field.json",
                "invalid-digest-length.json",
                "invalid-timestamp-no-offset.json",
                "invalid-same-producer-consumer.json",
                "invalid-expiry-before-created.json"
        };
        for (String name : invalidFixtures) {
            assertThrows(IllegalArgumentException.class,
                    () -> codec.decode(fixture(name)), name);
        }
    }

}
