package com.vvn01.ude.adapter.json;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;

/** Executes the versioned UDE exchange-envelope JSON Schema shipped by ude-core. */
public final class ExchangeEnvelopeJsonSchemaValidator {
    private static final int MAX_JSON_CHARS = 1_048_576;
    private static final String SCHEMA_RESOURCE =
            "/schema/ude-exchange-envelope-1.0.schema.json";

    private final ObjectMapper mapper;
    private final JsonSchema schema;

    public ExchangeEnvelopeJsonSchemaValidator() {
        JsonFactory factory = JsonFactory.builder()
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .build();
        this.mapper = new ObjectMapper(factory)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        try (InputStream input = ExchangeEnvelopeJsonSchemaValidator.class
                .getResourceAsStream(SCHEMA_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("UDE v1 exchange schema resource is missing");
            }
            this.schema = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012)
                    .getSchema(input);
        } catch (IOException ex) {
            throw new IllegalStateException("UDE v1 exchange schema could not be loaded", ex);
        }
    }

    public void validate(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("UDE-JSON-SCHEMA-001: JSON document is required");
        }
        if (json.length() > MAX_JSON_CHARS) {
            throw new IllegalArgumentException("UDE-JSON-SCHEMA-001: JSON document exceeds the configured size limit");
        }
        try {
            JsonNode instance = mapper.readTree(json);
            validate(instance);
        } catch (IOException ex) {
            throw new IllegalArgumentException("UDE-JSON-SCHEMA-001: malformed JSON document");
        }
    }

    public void validate(JsonNode instance) {
        if (instance == null || !instance.isObject()) {
            throw new IllegalArgumentException("UDE-JSON-SCHEMA-001: envelope must be a JSON object");
        }
        Set<ValidationMessage> errors = schema.validate(instance);
        if (!errors.isEmpty()) {
            String details = errors.stream()
                    .map(ValidationMessage::getMessage)
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(
                    "UDE-JSON-SCHEMA-001: JSON Schema validation failed: " + details);
        }
    }
}
