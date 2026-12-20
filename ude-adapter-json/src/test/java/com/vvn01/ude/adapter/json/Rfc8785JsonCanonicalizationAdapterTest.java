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
    void rejectsUnsafeIntegerAndOutOfRangeFloatingPoint() {
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("9007199254740992"));
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("1e400"));
        assertThrows(IllegalArgumentException.class,
                () -> canonicalText("1e-4000"));
    }

    @Test
    void rejectsEmptyAndOversizedInput() {
        assertThrows(IllegalArgumentException.class,
                () -> adapter.canonicalize(new byte[0]));
        assertThrows(IllegalArgumentException.class,
                () -> adapter.canonicalize(new byte[1_048_577]));
    }
}
