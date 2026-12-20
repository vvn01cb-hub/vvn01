package com.vvn01.ude.audit;

import com.vvn01.ude.port.AuditCheckpointSignatureVerifier;
import com.vvn01.ude.port.AuditCheckpointStore;
import com.vvn01.ude.port.AuditChainLink;
import com.vvn01.ude.port.ExchangeAuditEvent;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Verifies a complete chain against the latest independently stored signed head.
 * Anti-rollback strength depends on the checkpoint store being independently
 * protected and the signature verifier using trusted managed keys.
 */
public final class AuditChainCheckpointVerifier {
    private final AuditChainIntegrityService chainIntegrity;
    private final AuditCheckpointStore checkpointStore;
    private final AuditCheckpointSignatureVerifier signatureVerifier;

    public AuditChainCheckpointVerifier(
            AuditChainIntegrityService chainIntegrity,
            AuditCheckpointStore checkpointStore,
            AuditCheckpointSignatureVerifier signatureVerifier) {
        this.chainIntegrity = Objects.requireNonNull(chainIntegrity, "chainIntegrity");
        this.checkpointStore = Objects.requireNonNull(checkpointStore, "checkpointStore");
        this.signatureVerifier = Objects.requireNonNull(signatureVerifier, "signatureVerifier");
    }

    public boolean verifyLatest(
            List<ExchangeAuditEvent> events, List<AuditChainLink> links) {
        if (events == null || links == null || events.isEmpty()
                || events.size() != links.size()
                || !chainIntegrity.verify(events, links)) {
            return false;
        }
        final AuditChainCheckpoint checkpoint;
        final boolean signatureValid;
        try {
            checkpoint = checkpointStore.latestCheckpoint();
            signatureValid = checkpoint != null && signatureVerifier.verify(checkpoint);
        } catch (RuntimeException verificationFailure) {
            return false;
        }
        if (!signatureValid) {
            return false;
        }
        AuditChainLink head = links.get(links.size() - 1);
        Instant latestEventTime = events.stream()
                .map(ExchangeAuditEvent::occurredAt)
                .max(Instant::compareTo)
                .orElseThrow();
        return !checkpoint.signedAt().isBefore(latestEventTime)
                && checkpoint.sequence() == head.sequence()
                && MessageDigest.isEqual(
                        checkpoint.chainHeadHash().getBytes(java.nio.charset.StandardCharsets.US_ASCII),
                        head.entryHash().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
    }
}
