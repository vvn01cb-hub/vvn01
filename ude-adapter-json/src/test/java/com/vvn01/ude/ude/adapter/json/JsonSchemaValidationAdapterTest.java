package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import com.vvn01.ude.validation.ValidationOutcome;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class JsonSchemaValidationAdapterTest {
    private ExchangeEnvelope sample() {
        Instant created = Instant.parse("2026-12-20T00:00:00Z");
        return new ExchangeEnvelope(
                "example.exchange", new ContractVersion("1.0.0"),
                new ExchangeId("EXAMPLE-VALIDATION-1"), "corr-1", "idem-1",
                created, created.plusSeconds(3600), "system-a", "system-b",
                "EXAMPLE_PURPOSE", "INTERNAL", "approval-ref", "opaque:payload",
                new PayloadIntegrity("SHA-256", new byte[32],
                        "CANONICAL_JSON_V1", created));
    }

    @Test
    void implementsCorePortAndReturnsExchangeBoundPassReport() {
        Instant evaluatedAt = Instant.parse("2026-12-20T01:00:00Z");
        var adapter = new JsonSchemaValidationAdapter(
                new ExchangeEnvelopeJsonCodec(),
                new ExchangeEnvelopeJsonSchemaValidator(),
                Clock.fixed(evaluatedAt, ZoneOffset.UTC));

        var report = adapter.validate(sample());

        assertEquals(sample().exchangeId(), report.exchangeId());
        assertEquals(ValidationOutcome.PASS, report.outcome());
        assertTrue(report.issues().isEmpty());
        assertEquals(evaluatedAt, report.evaluatedAt());
        assertEquals("1.0.0", report.schemaVersion());
        assertEquals("ude-json-schema-validator", report.validatorIdentity());
    }

    @Test
    void rejectsNullEnvelopeRatherThanProducingPass() {
        var adapter = new JsonSchemaValidationAdapter();
        assertThrows(NullPointerException.class, () -> adapter.validate(null));
    }
}
