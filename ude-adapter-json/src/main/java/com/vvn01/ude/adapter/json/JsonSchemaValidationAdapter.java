package com.vvn01.ude.adapter.json;

import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.port.SchemaValidationPort;
import com.vvn01.ude.validation.ValidationIssue;
import com.vvn01.ude.validation.ValidationOutcome;
import com.vvn01.ude.validation.ValidationReport;
import com.vvn01.ude.validation.ValidationSeverity;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Bridges the strict v1 JSON Schema validator to the core validation port.
 * A PASS is limited to wire-schema validation; it does not establish source
 * authenticity, payload integrity, authorization, or factual correctness.
 */
public final class JsonSchemaValidationAdapter implements SchemaValidationPort {
    private static final String VALIDATOR_ID = "ude-json-schema-validator";
    private static final String VALIDATOR_VERSION = "1.0.0";
    private static final String POLICY_VERSION = "ude-schema-policy-v1";

    private final ExchangeEnvelopeJsonCodec codec;
    private final ExchangeEnvelopeJsonSchemaValidator schemaValidator;
    private final Clock clock;

    public JsonSchemaValidationAdapter() {
        this(new ExchangeEnvelopeJsonCodec(), new ExchangeEnvelopeJsonSchemaValidator(), Clock.systemUTC());
    }

    public JsonSchemaValidationAdapter(
            ExchangeEnvelopeJsonCodec codec,
            ExchangeEnvelopeJsonSchemaValidator schemaValidator,
            Clock clock) {
        this.codec = Objects.requireNonNull(codec, "codec");
        this.schemaValidator = Objects.requireNonNull(schemaValidator, "schemaValidator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public ValidationReport validate(ExchangeEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope");
        ValidationOutcome outcome;
        List<ValidationIssue> issues;
        try {
            schemaValidator.validate(codec.encode(envelope));
            outcome = ValidationOutcome.PASS;
            issues = List.of();
        } catch (RuntimeException exception) {
            outcome = ValidationOutcome.FAIL;
            issues = List.of(new ValidationIssue(
                    "UDE-SCHEMA-001",
                    ValidationSeverity.ERROR,
                    "Exchange envelope failed the configured JSON Schema validation.",
                    null,
                    null));
        }
        return new ValidationReport(
                envelope.exchangeId(),
                UUID.randomUUID().toString(),
                outcome,
                issues,
                VALIDATOR_ID,
                VALIDATOR_VERSION,
                clock.instant(),
                POLICY_VERSION,
                envelope.schemaVersion().value());
    }
}
