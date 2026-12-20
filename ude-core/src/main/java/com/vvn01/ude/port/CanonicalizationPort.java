package com.vvn01.ude.port;

/**
 * Adapter contract for a named, versioned payload canonicalization profile.
 *
 * Implementations must be deterministic and conform to the exact profile
 * identifier they expose. They must not silently fall back to another profile.
 */
public interface CanonicalizationPort {
    /** Exact profile identifier, including its version. */
    String profileId();

    /**
     * Canonicalizes caller-supplied payload bytes according to {@link #profileId()}.
     * Implementations must reject malformed or unsupported input.
     */
    byte[] canonicalize(byte[] payloadBytes);
}
