package com.scamtruth.integration;

import com.scamtruth.terminal.TerminalChannel;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntegrationIntegrityEngineTests {
    private final IntegrationIntegrityEngine engine = new IntegrationIntegrityEngine();

    @Test
    void acceptsCanonicalInputWithCompleteIdentityAndTraceFields() {
        var input = new CanonicalInput("case-1", "event-1", "trace-1",
            TerminalChannel.API, "API", "測試內容", Instant.parse("2026-12-20T00:00:00Z"));

        assertDoesNotThrow(() -> engine.validate(input));
    }

    @Test
    void rejectsNullCanonicalInput() {
        assertThrows(IllegalArgumentException.class, () -> engine.validate((CanonicalInput) null));
    }

    @Test
    void rejectsMissingRequiredEnvelopeFieldsAtConstruction() {
        var receivedAt = Instant.parse("2026-12-20T00:00:00Z");

        assertThrows(IllegalArgumentException.class, () -> new CanonicalInput(
            "", "event-1", "trace-1", TerminalChannel.API, "API", "測試內容", receivedAt));
        assertThrows(IllegalArgumentException.class, () -> new CanonicalInput(
            "case-1", "", "trace-1", TerminalChannel.API, "API", "測試內容", receivedAt));
        assertThrows(IllegalArgumentException.class, () -> new CanonicalInput(
            "case-1", "event-1", "", TerminalChannel.API, "API", "測試內容", receivedAt));
        assertThrows(IllegalArgumentException.class, () -> new CanonicalInput(
            "case-1", "event-1", "trace-1", TerminalChannel.API, "API", " ", receivedAt));
    }
}
