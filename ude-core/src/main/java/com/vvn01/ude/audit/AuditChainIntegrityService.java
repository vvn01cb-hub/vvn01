package com.vvn01.ude.audit;

import com.vvn01.ude.port.AuditChainLink;
import com.vvn01.ude.port.ExchangeAuditEvent;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Deterministic SHA-256 audit-chain calculation and verification.
 *
 * This verifies the supplied chain segment only. It cannot detect deletion of
 * a valid suffix or whole-chain rollback without an independently protected
 * checkpoint or signed chain head.
 */
public final class AuditChainIntegrityService {
    public static final String CANONICALIZATION_VERSION = "SHA-256/UDE_AUDIT_EVENT_V1";
    private static final String GENESIS_HASH = "0".repeat(64);

    public String genesisHash() {
        return GENESIS_HASH;
    }

    public AuditChainLink createLink(long sequence,
                                     ExchangeAuditEvent event,
                                     String previousEntryHash) {
        Objects.requireNonNull(event, "event");
        requireHash(previousEntryHash);
        if (sequence < 1) {
            throw new IllegalArgumentException("UDE-AUDIT-001: sequence must be positive");
        }
        String normalizedPreviousHash = previousEntryHash.toLowerCase(java.util.Locale.ROOT);
        String entryHash = hash(canonicalBytes(sequence, event, normalizedPreviousHash));
        return new AuditChainLink(sequence, event.eventId(), normalizedPreviousHash,
                entryHash, CANONICALIZATION_VERSION);
    }

    /**
     * Verifies a complete chain segment beginning at sequence 1 and the
     * genesis hash. Returns false for any gap, reordering, mismatch or mutation.
     */
    public boolean verify(List<ExchangeAuditEvent> events, List<AuditChainLink> links) {
        if (events == null || links == null || events.isEmpty()
                || events.size() != links.size()) return false;
        String previousHash = GENESIS_HASH;
        Set<String> eventIds = new HashSet<>();
        for (int i = 0; i < events.size(); i++) {
            ExchangeAuditEvent event = events.get(i);
            AuditChainLink link = links.get(i);
            if (event == null || link == null || !eventIds.add(event.eventId())) return false;
            long expectedSequence = i + 1L;
            if (link.sequence() != expectedSequence
                    || !event.eventId().equals(link.eventId())
                    || !CANONICALIZATION_VERSION.equals(link.canonicalizationVersion())
                    || !previousHash.equalsIgnoreCase(link.previousEntryHash())) {
                return false;
            }
            String calculated = hash(canonicalBytes(expectedSequence, event, previousHash));
            if (!constantTimeHexEquals(calculated, link.entryHash())) return false;
            previousHash = calculated;
        }
        return true;
    }

    private static byte[] canonicalBytes(long sequence,
                                         ExchangeAuditEvent event,
                                         String previousHash) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                out.writeLong(sequence);
                writeString(out, CANONICALIZATION_VERSION);
                writeString(out, previousHash.toLowerCase(java.util.Locale.ROOT));
                writeString(out, event.eventId());
                writeString(out, event.exchangeId().value());
                writeString(out, event.eventCode());
                writeString(out, event.actorId());
                writeString(out, event.occurredAt().toString());
                writeString(out, event.evidenceReference());
            }
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("In-memory audit canonicalization failed", impossible);
        }
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        out.writeInt(encoded.length);
        out.write(encoded);
    }

    private static String hash(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    private static boolean constantTimeHexEquals(String expected, String actual) {
        try {
            return MessageDigest.isEqual(
                    HexFormat.of().parseHex(expected),
                    HexFormat.of().parseHex(actual));
        } catch (IllegalArgumentException malformedHex) {
            return false;
        }
    }

    private static void requireHash(String value) {
        if (value == null || !value.matches("[0-9a-fA-F]{64}")) {
            throw new IllegalArgumentException(
                    "UDE-AUDIT-002: previous entry hash must be a SHA-256 hex digest");
        }
    }
}
