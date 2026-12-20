package com.vvn01.ude.integrity;

import com.vvn01.ude.common.DomainException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Set;

/** Immutable digest metadata. Digest is identity evidence, not proof of source or truth. */
public final class PayloadIntegrity {
    private static final Set<String> ALGORITHMS = Set.of("SHA-256", "SHA-384", "SHA-512");
    private final String algorithm;
    private final byte[] digest;
    private final String canonicalizationProfile;
    private final Instant createdAt;

    public PayloadIntegrity(String algorithm, byte[] digest,
                            String canonicalizationProfile, Instant createdAt) {
        if (algorithm == null || !ALGORITHMS.contains(algorithm)
                || digest == null || digest.length == 0
                || canonicalizationProfile == null || canonicalizationProfile.isBlank()
                || createdAt == null) {
            throw new DomainException("UDE-DOM-004", "Invalid payload integrity metadata");
        }
        int expectedLength = switch (algorithm) {
            case "SHA-256" -> 32;
            case "SHA-384" -> 48;
            case "SHA-512" -> 64;
            default -> throw new DomainException("UDE-DOM-004", "Unsupported digest algorithm");
        };
        if (digest.length != expectedLength) {
            throw new DomainException("UDE-DOM-004", "Digest length does not match algorithm");
        }
        this.algorithm = algorithm;
        this.digest = digest.clone();
        this.canonicalizationProfile = canonicalizationProfile;
        this.createdAt = createdAt;
    }

    public String algorithm() { return algorithm; }
    public byte[] digest() { return digest.clone(); }
    public String digestHex() { return HexFormat.of().formatHex(digest); }
    public String canonicalizationProfile() { return canonicalizationProfile; }
    public Instant createdAt() { return createdAt; }
}
