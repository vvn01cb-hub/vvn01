package com.vvn01.ude.port;

import com.vvn01.ude.identity.ExchangeId;
import com.vvn01.ude.provenance.BoundProvenanceMetadata;
import java.util.Optional;

/**
 * Resolves provenance metadata associated with an exchange.
 *
 * <p>Returned metadata is untrusted input, not proof of source authenticity,
 * custody, transformation execution or factual correctness. The returned
 * binding must carry the exact requested exchange identifier.</p>
 */
public interface ProvenanceMetadataResolverPort {

    /**
     * Returns metadata bound to the exact exchange, if present.
     * An empty result means unavailable/incomplete, never safe or verified.
     */
    Optional<BoundProvenanceMetadata> findByExchangeId(ExchangeId exchangeId);
}
