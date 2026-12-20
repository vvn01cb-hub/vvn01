package com.vvn01.ude.audit;

import static org.junit.jupiter.api.Assertions.*;

import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.port.*;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class AuditChainCheckpointVerifierTest {
    private final AuditChainIntegrityService integrity = new AuditChainIntegrityService();

    private ExchangeAuditEvent event() {
        return new ExchangeAuditEvent("event-1", new ExchangeId("exchange-1"),
                "ACCEPTED", "system-1", Instant.parse("2026-12-20T00:00:00Z"), "evidence-1");
    }

    private AuditChainLink link(ExchangeAuditEvent event) {
        return integrity.createLink(1, event, integrity.genesisHash());
    }

    private AuditChainCheckpoint checkpoint(AuditChainLink link) {
        return new AuditChainCheckpoint(link.sequence(), link.entryHash(),
                "audit-key-1", Instant.parse("2026-12-20T00:01:00Z"), new byte[]{1, 2, 3});
    }

    @Test
    void acceptsChainMatchingTrustedSignedCheckpoint() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpoint checkpoint = checkpoint(link);
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> checkpoint, ignored -> true);
        assertTrue(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void rejectsInvalidCheckpointSignature() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> checkpoint(link), ignored -> false);
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void rejectsOlderCheckpointAndRollback() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpoint older = new AuditChainCheckpoint(2, "f".repeat(64),
                "audit-key-1", Instant.parse("2026-12-20T00:01:00Z"), new byte[]{1});
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> older, ignored -> true);
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void rejectsMissingCheckpoint() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> null, ignored -> true);
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void checkpointDefensivelyCopiesSignature() {
        byte[] signature = new byte[]{1, 2, 3};
        AuditChainCheckpoint checkpoint = new AuditChainCheckpoint(1, "a".repeat(64),
                "key-1", Instant.EPOCH, signature);
        signature[0] = 9;
        assertEquals(1, checkpoint.signature()[0]);
        byte[] returned = checkpoint.signature();
        returned[0] = 8;
        assertEquals(1, checkpoint.signature()[0]);
    }
    @Test
    void rejectsCheckpointSignedBeforeLatestEvent() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpoint staleTime = new AuditChainCheckpoint(
                1, link.entryHash(), "audit-key-1",
                Instant.parse("2026-12-19T23:59:59Z"), new byte[]{1});
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> staleTime, ignored -> true);
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void failsClosedWhenCheckpointStoreThrows() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> { throw new IllegalStateException("store unavailable"); },
                ignored -> true);
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void failsClosedWhenSignatureVerifierThrows() {
        ExchangeAuditEvent event = event();
        AuditChainLink link = link(event);
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> checkpoint(link),
                ignored -> { throw new IllegalStateException("key service unavailable"); });
        assertFalse(verifier.verifyLatest(List.of(event), List.of(link)));
    }

    @Test
    void checkpointSigningPayloadIsStableAndBindsAllUnsignedFields() {
        Instant signedAt = Instant.parse("2026-12-20T00:01:00Z");
        AuditChainCheckpoint first = new AuditChainCheckpoint(
                7, "a".repeat(64), "audit-key-1", signedAt, new byte[]{1});
        AuditChainCheckpoint sameFieldsDifferentSignature = new AuditChainCheckpoint(
                7, "a".repeat(64), "audit-key-1", signedAt, new byte[]{9});
        AuditChainCheckpoint changedKey = new AuditChainCheckpoint(
                7, "a".repeat(64), "audit-key-2", signedAt, new byte[]{1});
        assertArrayEquals(AuditCheckpointSigningPayload.canonicalBytes(first),
                AuditCheckpointSigningPayload.canonicalBytes(sameFieldsDifferentSignature));
        assertFalse(java.util.Arrays.equals(
                AuditCheckpointSigningPayload.canonicalBytes(first),
                AuditCheckpointSigningPayload.canonicalBytes(changedKey)));
    }


    @Test
    void checkpointMustFollowMaximumEventTimestampNotJustLastSequence() {
        ExchangeAuditEvent first = new ExchangeAuditEvent("event-1",
                new ExchangeId("exchange-1"), "ACCEPTED", "system-1",
                Instant.parse("2026-12-20T00:05:00Z"), "evidence-1");
        ExchangeAuditEvent second = new ExchangeAuditEvent("event-2",
                new ExchangeId("exchange-1"), "REVIEWED", "system-1",
                Instant.parse("2026-12-20T00:01:00Z"), "evidence-2");
        AuditChainLink firstLink = integrity.createLink(1, first, integrity.genesisHash());
        AuditChainLink secondLink = integrity.createLink(2, second, firstLink.entryHash());
        AuditChainCheckpoint checkpoint = new AuditChainCheckpoint(
                2, secondLink.entryHash(), "audit-key-1",
                Instant.parse("2026-12-20T00:02:00Z"), new byte[]{1});
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> checkpoint, ignored -> true);
        assertFalse(verifier.verifyLatest(
                List.of(first, second), List.of(firstLink, secondLink)));
    }


    @Test
    void rejectsDeletedTailWhenTrustedCheckpointStillCommitsToFullChainHead() {
        ExchangeAuditEvent first = event();
        ExchangeAuditEvent second = new ExchangeAuditEvent("event-2",
                new ExchangeId("exchange-1"), "REVIEWED", "system-1",
                Instant.parse("2026-12-20T00:02:00Z"), "evidence-2");
        AuditChainLink firstLink = integrity.createLink(1, first, integrity.genesisHash());
        AuditChainLink secondLink = integrity.createLink(2, second, firstLink.entryHash());
        AuditChainCheckpoint trustedFullHead = new AuditChainCheckpoint(
                secondLink.sequence(), secondLink.entryHash(), "audit-key-1",
                Instant.parse("2026-12-20T00:03:00Z"), new byte[]{1, 2, 3});
        AuditChainCheckpointVerifier verifier = new AuditChainCheckpointVerifier(
                integrity, () -> trustedFullHead, ignored -> true);

        // Simulate deletion/truncation of the final persisted event and link.
        assertFalse(verifier.verifyLatest(List.of(first), List.of(firstLink)));
        assertTrue(verifier.verifyLatest(
                List.of(first, second), List.of(firstLink, secondLink)));
    }


}
