package com.vvn01.ude.handoff;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HandoffReceiptTest {
    @Test
    void receiptDoesNotImplySuccessfulProcessing() {
        HandoffReceipt receipt = new HandoffReceipt(
                new ExchangeId("ex-1"), "recipient-1", "receipt-1",
                Instant.EPOCH, null, null, false);

        assertFalse(receipt.processingSucceeded());
        assertNull(receipt.processingCompletedAt());
    }

    @Test
    void successfulProcessingRequiresCompletionEvidence() {
        assertThrows(IllegalArgumentException.class, () -> new HandoffReceipt(
                new ExchangeId("ex-2"), "recipient-2", "receipt-2",
                Instant.EPOCH, null, null, true));

        assertDoesNotThrow(() -> new HandoffReceipt(
                new ExchangeId("ex-3"), "recipient-3", "receipt-3",
                Instant.EPOCH, "processing-3", Instant.EPOCH.plusSeconds(1), true));
    }

    @Test
    void processingCannotCompleteBeforeReceipt() {
        assertThrows(IllegalArgumentException.class, () -> new HandoffReceipt(
                new ExchangeId("ex-4"), "recipient-4", "receipt-4",
                Instant.EPOCH.plusSeconds(10), "processing-4", Instant.EPOCH, true));
    }

    @Test
    void optionalProcessingReferenceMustBeBoundedAndNonBlankWhenPresent() {
        assertThrows(IllegalArgumentException.class, () -> new HandoffReceipt(
                new ExchangeId("ex-5"), "recipient-5", "receipt-5",
                Instant.EPOCH, " ", null, false));
        assertThrows(IllegalArgumentException.class, () -> new HandoffReceipt(
                new ExchangeId("ex-6"), "recipient-6", "receipt-6",
                Instant.EPOCH, "x".repeat(257), null, false));
    }
}
