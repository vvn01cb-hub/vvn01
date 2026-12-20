package com.vvn01.ude.adapter.json;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.erdtman.jcs.JsonCanonicalizer;
import com.vvn01.ude.port.CanonicalizationPort;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

/**
 * RFC 8785 JSON Canonicalization Scheme adapter.
 *
 * A strict Jackson preflight enforces duplicate-name, Unicode, I-JSON number,
 * input-size and nesting constraints before delegating canonical serialization
 * to the RFC 8785 implementation listed by the RFC's Appendix G.
 */
public final class Rfc8785JsonCanonicalizationAdapter implements CanonicalizationPort {
    public static final String PROFILE_ID = "JCS_RFC8785_V1";
    private static final int MAX_INPUT_BYTES = 1_048_576;
    private static final BigInteger MAX_SAFE_INTEGER =
            new BigInteger("9007199254740991");
    private static final String ROOT_PREFIX = "{\"_ude_jcs_root\":";

    private final ObjectMapper preflightMapper;

    public Rfc8785JsonCanonicalizationAdapter() {
        JsonFactory factory = JsonFactory.builder()
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .streamReadConstraints(StreamReadConstraints.builder()
                        .maxNestingDepth(100)
                        .maxStringLength(MAX_INPUT_BYTES)
                        .maxNumberLength(1000)
                        .build())
                .build();
        this.preflightMapper = new ObjectMapper(factory)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)
                .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    }

    @Override
    public String profileId() {
        return PROFILE_ID;
    }

    @Override
    public byte[] canonicalize(byte[] payloadBytes) {
        if (payloadBytes == null || payloadBytes.length == 0) {
            throw new IllegalArgumentException("UDE-JCS-001: JSON payload bytes are required");
        }
        if (payloadBytes.length > MAX_INPUT_BYTES) {
            throw new IllegalArgumentException("UDE-JCS-001: JSON payload exceeds the size limit");
        }

        final String json;
        try {
            json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(payloadBytes)).toString();
        } catch (CharacterCodingException ex) {
            throw new IllegalArgumentException("UDE-JCS-002: Payload is not valid UTF-8", ex);
        }
        if (json.startsWith("\uFEFF")) {
            throw new IllegalArgumentException("UDE-JCS-002: UTF-8 BOM is not permitted");
        }

        final JsonNode parsed;
        try {
            parsed = preflightMapper.readTree(json);
        } catch (IOException | RuntimeException ex) {
            throw new IllegalArgumentException("UDE-JCS-002: Invalid or unsupported JSON input", ex);
        }
        if (parsed == null) {
            throw new IllegalArgumentException("UDE-JCS-002: JSON value is required");
        }
        validateIJson(parsed);

        // The upstream JCS parser accepts object/array roots. Wrapping the
        // already-validated value preserves RFC 8785 behavior for scalar roots.
        try {
            JsonCanonicalizer canonicalizer =
                    new JsonCanonicalizer((ROOT_PREFIX + json + "}").getBytes(StandardCharsets.UTF_8));
            String result = canonicalizer.getEncodedString();
            if (!result.startsWith(ROOT_PREFIX) || !result.endsWith("}")) {
                throw new IllegalStateException("Unexpected JCS wrapper serialization");
            }
            String canonicalValue =
                    result.substring(ROOT_PREFIX.length(), result.length() - 1);
            return canonicalValue.getBytes(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalArgumentException("UDE-JCS-003: RFC 8785 canonicalization failed", ex);
        }
    }

    private static void validateIJson(JsonNode node) {
        if (node.isTextual()) {
            validateUnicode(node.textValue());
            return;
        }
        if (node.isNumber()) {
            if (node.isIntegralNumber()) {
                BigInteger value = node.bigIntegerValue();
                if (value.abs().compareTo(MAX_SAFE_INTEGER) > 0) {
                    throw new IllegalArgumentException(
                            "UDE-JCS-004: Integer exceeds the I-JSON safe integer range");
                }
            } else {
                BigDecimal value = node.decimalValue();
                double binary64 = value.doubleValue();
                if (!Double.isFinite(binary64)
                        || (binary64 == 0.0d && value.signum() != 0)) {
                    throw new IllegalArgumentException(
                            "UDE-JCS-004: Number is outside the supported IEEE 754 range");
                }
            }
            return;
        }
        if (node.isObject()) {
            Iterator<String> names = node.fieldNames();
            while (names.hasNext()) {
                validateUnicode(names.next());
            }
            for (JsonNode child : node) {
                validateIJson(child);
            }
            return;
        }
        if (node.isArray()) {
            for (JsonNode child : node) {
                validateIJson(child);
            }
        }
    }

    private static void validateUnicode(String value) {
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (Character.isHighSurrogate(current)) {
                if (i + 1 >= value.length()
                        || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    throw new IllegalArgumentException(
                            "UDE-JCS-005: Unpaired high surrogate is not valid Unicode");
                }
                i++;
            } else if (Character.isLowSurrogate(current)) {
                throw new IllegalArgumentException(
                        "UDE-JCS-005: Unpaired low surrogate is not valid Unicode");
            }
        }
    }
}
