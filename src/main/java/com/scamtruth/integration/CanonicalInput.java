package com.scamtruth.integration;

import com.scamtruth.terminal.TerminalChannel;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Canonical envelope shared by every terminal. Terminal metadata never changes judgment. */
public record CanonicalInput(
    String caseId,
    String eventId,
    String traceId,
    TerminalChannel channel,
    String source,
    String rawText,
    Instant receivedAt
) {
    public CanonicalInput {
        if (caseId == null || caseId.isBlank()) throw new IllegalArgumentException("caseId 不可為空");
        if (eventId == null || eventId.isBlank()) throw new IllegalArgumentException("eventId 不可為空");
        if (traceId == null || traceId.isBlank()) throw new IllegalArgumentException("traceId 不可為空");
        Objects.requireNonNull(channel, "channel 不可為空");
        if (source == null || source.isBlank()) throw new IllegalArgumentException("source 不可為空");
        if (rawText == null || rawText.isBlank()) throw new IllegalArgumentException("rawText 不可為空");
        Objects.requireNonNull(receivedAt, "receivedAt 不可為空");
    }

    public static CanonicalInput terminal(TerminalChannel channel, String caseId, String rawText) {
        return new CanonicalInput(caseId, UUID.randomUUID().toString(), UUID.randomUUID().toString(),
            channel, channel.name(), rawText, Instant.now());
    }
}
