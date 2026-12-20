package com.vvn01.ude.handoff;

import com.vvn01.ude.common.DomainException;
import com.vvn01.ude.identity.ExchangeId;
import java.time.Instant;

/** Receipt/processing evidence. A receipt is not proof that downstream processing succeeded. */
public record HandoffReceipt(
        ExchangeId exchangeId,
        String recipientSystemId,
        String receiptReference,
        Instant receivedAt,
        String processingReference,
        Instant processingCompletedAt,
        boolean processingSucceeded) {

    public HandoffReceipt {
        if (exchangeId == null) throw new DomainException("UDE-DOM-009", "exchangeId is required");
        require(recipientSystemId, "recipientSystemId");
        require(receiptReference, "receiptReference");
        if (receivedAt == null) throw new DomainException("UDE-DOM-009", "receivedAt is required");
        if (processingReference != null) require(processingReference, "processingReference");
        if (processingSucceeded && (processingReference == null || processingCompletedAt == null)) {
            throw new DomainException("UDE-DOM-009", "Successful processing requires completion evidence");
        }
        if (processingCompletedAt != null && processingCompletedAt.isBefore(receivedAt)) {
            throw new DomainException("UDE-DOM-009", "Processing completion cannot precede receipt");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new DomainException("UDE-DOM-009", field + " is required and bounded");
        }
    }
}
