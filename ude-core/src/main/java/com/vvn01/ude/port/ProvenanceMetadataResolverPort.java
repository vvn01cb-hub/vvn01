package com.vvn01.ude.port;

import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.provenance.ProvenanceMetadata;
import java.util.Optional;

/**
 * Resolves the immutable provenance metadata associated with an exchange.
 *
 * <p>This port retrieves a metadata record only. A returned record is
 * untrusted input and is not proof of source authenticity, custody,
 * transformation execution or factual correctness. Implementations must
 * scope lookups to the exact exchange identifier and must not silently
 * substitute metadata belonging to another exchange.</p>
 */
public interface ProvenanceMetadataResolverPort {

    /**
     * Returns the provenance metadata bound to the exact exchange, if present.
     * An empty result means provenance is unavailable/incomplete, not safe.
     */
    Optional<ProvenanceMetadata> findByExchangeId(ExchangeId exchangeId);
}
