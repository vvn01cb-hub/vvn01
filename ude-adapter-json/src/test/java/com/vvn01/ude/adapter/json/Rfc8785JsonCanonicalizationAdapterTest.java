package com.vvn01.ude.adapter.json;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class Rfc8785JsonCanonicalizationAdapterTest {
    private final Rfc8785JsonCanonicalizationAdapter adapter =
            new Rfc8785JsonCanonicalizationAdapter();

    private byte[] canonical(String json) {
        return adapter.canonicalize(json.getBytes(StandardCharsets.UTF_8));
    }

    private String canonicalText(String json) {
        return new String(canonical(json), StandardCharsets.UTF_8);
    }

    @Test
    void exposesVersionedProfile() {
        assertEquals("JCS_RFC8785_V1", adapter.profileId());
    }

    @Test
    void sortsObjectPropertiesRecursivelyAndRemovesWhitespace() {
        assertEquals("{\"a\":1,\"b\":{\"a\":3,\"z\":2}}",
                canonicalText("{ \"b\": { \"z\": 2, \"a\": 3 }, \"a\": 1 }"));
    }

    @Test
    void preservesArrayOrder() {
        assertEquals("[3,1,2]", canonicalText("[3, 1, 2]"));
    }

    @Test
    void supportsScalarRootValues() {
        assertEquals("\"hello\"", canonicalText("\"hello\""));
        assertEquals("true", canonicalText("true"));
        assertEquals("null", canonicalText("null"));
        assertEquals("42", canonicalText("42"));
    }

    @Test
    void serializesNumbersUsingEcmaScriptCompatibleRules() {
        assertEquals("0", canonicalText("-0"));
        assertEquals("333333333.3333333", canonicalText("333333333.33333329"));
        assertEquals("1e+30", canonicalText("1E30"));
    }

    @Test
    void rejectsDuplicateNamesAtEveryDepthIncludingNullValues() {
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("{\"x\":null,\"x\":1}"));
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("{\"outer\":{\"x\":1,\"x\":2}}"));
    }

    @Test
    void rejectsInvalidUnicodeAndMalformedUtf8() {
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("{\"x\":\"\\uD800\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> adapter.canonicalize(new byte[] {(byte) 0xC3, (byte) 0x28}));
    }

    @Test
    void acceptsRfc8785AppendixBIntegersBeyondJavascriptSafeIntegerGuidance() {
        assertEquals("9007199254740992", canonicalText("9007199254740992"));
        assertEquals("295147905179352830000",
                canonicalText("295147905179352830000"));
    }

    @Test
    void matchesRepresentativeRfc8785AppendixBNumberVectors() {
        assertEquals("5e-324", canonicalText("5e-324"));
        assertEquals("-5e-324", canonicalText("-5e-324"));
        assertEquals("1.7976931348623157e+308",
                canonicalText("1.7976931348623157e+308"));
        assertEquals("-1.7976931348623157e+308",
                canonicalText("-1.7976931348623157e+308"));
        assertEquals("9.999999999999997e+22",
                canonicalText("9.999999999999997e+22"));
        assertEquals("1e+23", canonicalText("1e+23"));
        assertEquals("1.0000000000000001e+23",
                canonicalText("1.0000000000000001e+23"));
        assertEquals("999999999999999700000",
                canonicalText("999999999999999700000"));
        assertEquals("999999999999999900000",
                canonicalText("999999999999999900000"));
        assertEquals("1e+21", canonicalText("1e+21"));
        assertEquals("9.999999999999997e-7",
                canonicalText("9.999999999999997e-7"));
        assertEquals("0.000001", canonicalText("0.000001"));
        assertEquals("1424953923781206.2",
                canonicalText("1424953923781206.25"));
    }

    @Test
    void followsRfc8785Utf16PropertySortingIncludingSupplementaryCharacters() {
        String input = "{\\\"\\\\u20ac\\\":\\\"Euro Sign\\\","
                + "\\\"\\\\r\\\":\\\"Carriage Return\\\","
                + "\\\"\\\\ufb33\\\":\\\"Hebrew Letter Dalet With Dagesh\\\","
                + "\\\"1\\\":\\\"One\\\","
                + "\\\"\\\\ud83d\\\\ude00\\\":\\\"Emoji: Grinning Face\\\","
                + "\\\"\\\\u0080\\\":\\\"Control\\\","
                + "\\\"\\\\u00f6\\\":\\\"Latin Small Letter O With Diaeresis\\\"}";
        String expected = "{\\\"\\\\r\\\":\\\"Carriage Return\\\","
                + "\\\"1\\\":\\\"One\\\","
                + "\\\"\\\\u0080\\\":\\\"Control\\\","
                + "\\\"\\\\u00f6\\\":\\\"Latin Small Letter O With Diaeresis\\\","
                + "\\\"\\\\u20ac\\\":\\\"Euro Sign\\\","
                + "\\\"😀\\\":\\\"Emoji: Grinning Face\\\","
                + "\\\"\\\\ufb33\\\":\\\"Hebrew Letter Dalet With Dagesh\\\"}";
        assertEquals(expected, canonicalText(input));
    }

    @Test
    void rejectsNumbersOutsideTheIJsonBinary64Range() {
        assertThrows(IllegalArgumentException.class, () -> canonicalText("1e400"));
        assertThrows(IllegalArgumentException.class, () -> canonicalText("1e-4000"));
    }

    @Test
    void rejectsEmptyAndOversizedInput() {
        assertThrows(IllegalArgumentException.class,
                () -> adapter.canonicalize(new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> adapter.canonicalize(new byte[1_048_577]));
    }
}
