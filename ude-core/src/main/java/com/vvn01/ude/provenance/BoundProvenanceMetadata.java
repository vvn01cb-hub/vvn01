package com.vvn01.ude.provenance;

import com.vvn01.ude.identity.ExchangeId;
import java.util.Objects;

/** Explicit binding between one exchange and its untrusted provenance metadata. */
public record BoundProvenanceMetadata(ExchangeId exchangeId, ProvenanceMetadata metadata) {
    public BoundProvenanceMetadata {
        Objects.requireNonNull(exchangeId, "exchangeId");
        Objects.requireNonNull(metadata, "metadata");
    }
}
