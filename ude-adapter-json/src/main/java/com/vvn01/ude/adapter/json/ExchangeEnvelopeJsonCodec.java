package com.vvn01.ude.adapter.json;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vvn01.ude.contract.ContractVersion;
import com.vvn01.ude.contract.ExchangeEnvelope;
import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.integrity.PayloadIntegrity;
import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Strict v1 JSON boundary codec. It parses and maps envelopes only; it does not
 * authenticate producers, retrieve payloads, verify payload digests, authorize,
 * persist idempotency, or dispatch exchanges.
 */
public final class ExchangeEnvelopeJsonCodec {
    private static final int MAX_JSON_CHARS = 1_048_576;
    private static final Pattern RFC3339_OFFSET = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?(Z|[+-]\\d{2}:\\d{2})$");
    private static final Set<String> ENVELOPE_FIELDS = Set.of(
            "contractId", "schemaVersion", "exchangeId", "correlationId",
            "idempotencyKey", "createdAt", "expiresAt", "producerSystemId",
            "consumerSystemId", "purposeCode", "classificationCode",
            "authorizationRef", "payloadReference", "payloadIntegrity");
    private static final Set<String> INTEGRITY_FIELDS = Set.of(
            "algorithm", "digestHex", "canonicalizationProfile", "createdAt");

    private final ObjectMapper mapper;
    private final ExchangeEnvelopeJsonSchemaValidator schemaValidator;

    public ExchangeEnvelopeJsonCodec() {
        JsonFactory factory = JsonFactory.builder()
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .build();
        this.mapper = new ObjectMapper(factory)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        this.schemaValidator = new ExchangeEnvelopeJsonSchemaValidator();
    }

    public ExchangeEnvelope decode(String json) {
        if (json == null || json.isBlank()) {
            throw invalid("JSON document is required");
        }
        if (json.length() > MAX_JSON_CHARS) {
            throw invalid("JSON document exceeds the configured size limit");
        }
        try {
            JsonNode root = mapper.readTree(json);
            schemaValidator.validate(root);
            requireObject(root, "envelope");
            rejectUnknown(root, ENVELOPE_FIELDS, "envelope");
            JsonNode integrity = required(root, "payloadIntegrity");
            requireObject(integrity, "payloadIntegrity");
            rejectUnknown(integrity, INTEGRITY_FIELDS, "payloadIntegrity");

            String algorithm = text(integrity, "algorithm");
            String digestHex = text(integrity, "digestHex");
            if (!digestHex.matches("^(?:[0-9a-f]{64}|[0-9a-f]{96}|[0-9a-f]{128})$")) {
                throw invalid("digestHex must be lowercase hexadecimal of a supported digest length");
            }

            PayloadIntegrity payloadIntegrity = new PayloadIntegrity(
                    algorithm,
                    HexFormat.of().parseHex(digestHex),
                    text(integrity, "canonicalizationProfile"),
                    timestamp(integrity, "createdAt"));

            return new ExchangeEnvelope(
                    text(root, "contractId"),
                    new ContractVersion(text(root, "schemaVersion")),
                    new ExchangeId(text(root, "exchangeId")),
                    text(root, "correlationId"),
                    text(root, "idempotencyKey"),
                    timestamp(root, "createdAt"),
                    timestamp(root, "expiresAt"),
                    text(root, "producerSystemId"),
                    text(root, "consumerSystemId"),
                    text(root, "purposeCode"),
                    text(root, "classificationCode"),
                    text(root, "authorizationRef"),
                    text(root, "payloadReference"),
                    payloadIntegrity);
        } catch (IOException | DateTimeParseException | IllegalArgumentException ex) {
            if (ex instanceof com.vvn01.ude.common.DomainException domainException) {
                throw domainException;
            }
            throw invalid("Envelope JSON is malformed or violates the v1 wire contract");
        }
    }

    public String encode(ExchangeEnvelope envelope) {
        if (envelope == null) throw invalid("Envelope is required");
        ObjectNode root = mapper.createObjectNode();
        root.put("contractId", envelope.contractId());
        root.put("schemaVersion", envelope.schemaVersion().value());
        root.put("exchangeId", envelope.exchangeId().value());
        root.put("correlationId", envelope.correlationId());
        root.put("idempotencyKey", envelope.idempotencyKey());
        root.put("createdAt", envelope.createdAt().toString());
        root.put("expiresAt", envelope.expiresAt().toString());
        root.put("producerSystemId", envelope.producerSystemId());
        root.put("consumerSystemId", envelope.consumerSystemId());
        root.put("purposeCode", envelope.purposeCode());
        root.put("classificationCode", envelope.classificationCode());
        root.put("authorizationRef", envelope.authorizationRef());
        root.put("payloadReference", envelope.payloadReference());
        ObjectNode integrity = root.putObject("payloadIntegrity");
        integrity.put("algorithm", envelope.payloadIntegrity().algorithm());
        integrity.put("digestHex", envelope.payloadIntegrity().digestHex());
        integrity.put("canonicalizationProfile", envelope.payloadIntegrity().canonicalizationProfile());
        integrity.put("createdAt", envelope.payloadIntegrity().createdAt().toString());
        try {
            return mapper.writeValueAsString(root);
        } catch (IOException ex) {
            throw invalid("Envelope JSON could not be encoded");
        }
    }

    private static void requireObject(JsonNode node, String field) {
        if (node == null || !node.isObject()) throw invalid(field + " must be a JSON object");
    }

    private static JsonNode required(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) throw invalid(field + " is required");
        return value;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = required(node, field);
        if (!value.isTextual() || value.asText().isBlank()) {
            throw invalid(field + " must be a nonblank string");
        }
        return value.asText();
    }

    private static Instant timestamp(JsonNode node, String field) {
        String value = text(node, field);
        if (!RFC3339_OFFSET.matcher(value).matches()) {
            throw invalid(field + " must be RFC 3339 with an explicit UTC offset");
        }
        return OffsetDateTime.parse(value).toInstant();
    }

    private static void rejectUnknown(JsonNode node, Set<String> allowed, String field) {
        Iterator<String> names = node.fieldNames();
        while (names.hasNext()) {
            String name = names.next();
            if (!allowed.contains(name)) throw invalid("Unknown field in " + field);
        }
    }

    private static IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException("UDE-JSON-001: " + message);
    }
}
