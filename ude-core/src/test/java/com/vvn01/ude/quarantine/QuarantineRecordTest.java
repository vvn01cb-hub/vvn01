package com.vvn01.ude.quarantine;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuarantineRecordTest {
    @Test
    void unresolvedRecordCannotContainResolutionFields() {
        assertThrows(IllegalArgumentException.class, () -> new QuarantineRecord(
                "q-1", new ExchangeId("ex-1"), "POLICY_BLOCK",
                List.of("validation-1"), "artifact-1", "sha256:abc",
                List.of(), QuarantineState.OPEN, "reviewer", null, null));
    }

    @Test
    void resolvedRecordRequiresActorEvidenceAndTime() {
        assertThrows(IllegalArgumentException.class, () -> new QuarantineRecord(
                "q-2", new ExchangeId("ex-2"), "POLICY_BLOCK",
                List.of("validation-2"), "artifact-2", "sha256:def",
                List.of(), QuarantineState.RELEASED, null, null, null));

        assertDoesNotThrow(() -> new QuarantineRecord(
                "q-3", new ExchangeId("ex-3"), "POLICY_BLOCK",
                List.of("validation-3"), "artifact-3", "sha256:ghi",
                List.of(), QuarantineState.RELEASED, "reviewer-1", "approval-1", Instant.EPOCH));
    }

    @Test
    void validationAndCustodyListsAreImmutableSnapshots() {
        List<String> validations = new ArrayList<>(List.of("validation-4"));
        List<CustodyEvent> custody = new ArrayList<>();
        QuarantineRecord record = new QuarantineRecord(
                "q-4", new ExchangeId("ex-4"), "POLICY_BLOCK",
                validations, "artifact-4", "sha256:jkl", custody,
                QuarantineState.OPEN, null, null, null);

        validations.add("validation-5");
        assertEquals(List.of("validation-4"), record.triggeringValidationReferences());
        assertThrows(UnsupportedOperationException.class,
                () -> record.triggeringValidationReferences().add("validation-6"));
        assertThrows(UnsupportedOperationException.class,
                () -> record.custodyEvents().add(new CustodyEvent(
                        Instant.EPOCH, "actor", "PRESERVE", "digest", "evidence")));
    }
}
