package com.vvn01.ude.port;

import com.vvn01.ude.contract.ExchangeEnvelope;

/**
 * Verifies the actual payload bytes referenced by an exchange against the
 * envelope digest using the exact declared canonicalization profile.
 *
 * Implementations must retrieve the referenced bytes, canonicalize them with
 * the declared versioned profile, recompute the declared digest algorithm and
 * compare the result. Metadata-only inspection is not sufficient.
 */
public interface PayloadIntegrityVerificationPort {
    /** Returns true only after successful byte-level digest recomputation. */
    boolean verify(ExchangeEnvelope envelope);
}
