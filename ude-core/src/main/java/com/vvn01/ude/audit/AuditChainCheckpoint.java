package com.vvn01.ude.audit;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;

/** Signed, externally anchored head of an audit chain. */
public record AuditChainCheckpoint(
        long sequence,
        String chainHeadHash,
        String keyId,
        Instant signedAt,
        byte[] signature) {
    public AuditChainCheckpoint {
        if (sequence < 1 || chainHeadHash == null
                || !chainHeadHash.matches("[0-9a-f]{64}")
                || keyId == null || keyId.isBlank() || keyId.length() > 256
                || signedAt == null || signature == null || signature.length == 0
                || signature.length > 8192) {
            throw new DomainException("UDE-AUDIT-003", "Invalid signed audit checkpoint");
        }
        signature = signature.clone();
    }

    @Override
    public byte[] signature() {
        return signature.clone();
    }
}
