package com.vvn01.ude.port;

import com.vvn01.ude.common.DomainException;

/**
 * Structural reference for a SHA-256 audit-chain entry.
 * This record validates metadata shape only; it does not calculate or verify hashes.
 */
public record AuditChainLink(
        long sequence,
        String eventId,
        String previousEntryHash,
        String entryHash,
        String canonicalizationVersion) {

    public AuditChainLink {
        if (sequence < 1) {
            throw new DomainException("UDE-AUD-001", "sequence must be positive");
        }
        require(eventId, "eventId", 256);
        requireHash(previousEntryHash, "previousEntryHash");
        requireHash(entryHash, "entryHash");
        require(canonicalizationVersion, "canonicalizationVersion", 64);
        if (!canonicalizationVersion.equalsIgnoreCase("SHA-256")
                && !canonicalizationVersion.regionMatches(true, 0, "SHA-256/", 0, 8)) {
            throw new DomainException("UDE-AUD-001", "Only SHA-256 audit digests are supported");
        }
    }

    private static void requireHash(String value, String field) {
        if (value == null || !value.matches("[0-9a-fA-F]{64}")) {
            throw new DomainException("UDE-AUD-001", field + " must be a 64-character SHA-256 hex digest");
        }
    }

    private static void require(String value, String field, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new DomainException("UDE-AUD-001", field + " is required and bounded");
        }
    }
}
