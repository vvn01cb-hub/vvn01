package com.vvn01.ude.trust;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TrustRecordTest {
    @Test
    void preservesIndependentTrustDimensionsWithoutCollapsingThem() {
        TrustRecord record = new TrustRecord(
                new ExchangeId("exchange-1"),
                TrustState.SOURCE_VERIFIED,
                TrustState.CONTENT_VALIDATED,
                TrustState.UNKNOWN,
                TrustState.DISPUTED,
                TrustState.UNKNOWN,
                List.of("source-proof", "dispute-record"),
                "policy-1", "assessor-1", Instant.EPOCH, Instant.EPOCH.plusSeconds(60));

        assertEquals(TrustState.SOURCE_VERIFIED, record.sourceIdentityState());
        assertEquals(TrustState.CONTENT_VALIDATED, record.contentValidationState());
        assertEquals(TrustState.UNKNOWN, record.authorizationState());
        assertEquals(TrustState.DISPUTED, record.disputeState());
        assertEquals(TrustState.UNKNOWN, record.humanApprovalState());
    }

    @Test
    void evidenceReferencesAreDefensivelyCopiedAndImmutable() {
        List<String> evidence = new ArrayList<>(List.of("proof-1"));
        TrustRecord record = new TrustRecord(
                new ExchangeId("exchange-2"), TrustState.UNKNOWN, TrustState.UNKNOWN,
                TrustState.UNKNOWN, TrustState.UNKNOWN, TrustState.UNKNOWN,
                evidence, "policy-1", "assessor-1", Instant.EPOCH, null);

        evidence.add("proof-2");
        assertEquals(List.of("proof-1"), record.evidenceReferences());
        assertThrows(UnsupportedOperationException.class,
                () -> record.evidenceReferences().add("proof-3"));
    }

    @Test
    void expiryMustFollowAssessmentTime() {
        assertThrows(IllegalArgumentException.class, () -> new TrustRecord(
                new ExchangeId("exchange-3"), TrustState.UNKNOWN, TrustState.UNKNOWN,
                TrustState.UNKNOWN, TrustState.UNKNOWN, TrustState.UNKNOWN,
                List.of("proof"), "policy-1", "assessor-1", Instant.EPOCH, Instant.EPOCH));
    }
}
