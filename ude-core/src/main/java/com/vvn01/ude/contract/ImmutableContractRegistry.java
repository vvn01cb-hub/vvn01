package com.vvn01.ude.contract;

import com.vvn01.ude.port.ContractRegistry;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable, exact-match contract registry for a trusted startup configuration.
 *
 * <p>This implementation is a deterministic in-process snapshot. It does not
 * load configuration, approve contract publication, persist registry changes,
 * or provide distributed consistency. Production deployments must construct
 * it from an authenticated and reviewed configuration source.</p>
 */
public final class ImmutableContractRegistry implements ContractRegistry {
    private final Map<String, Set<ContractVersion>> supported;

    public ImmutableContractRegistry(Map<String, Set<ContractVersion>> registrations) {
        Objects.requireNonNull(registrations, "registrations");
        Map<String, Set<ContractVersion>> copy = new HashMap<>();
        registrations.forEach((contractId, versions) -> {
            if (contractId == null || contractId.isBlank() || contractId.length() > 256) {
                throw new IllegalArgumentException("Contract ID must be nonblank and bounded");
            }
            Objects.requireNonNull(versions, "registered versions");
            if (versions.isEmpty()) {
                throw new IllegalArgumentException("A registered contract must have at least one version");
            }
            Set<ContractVersion> versionCopy = new HashSet<>();
            for (ContractVersion version : versions) {
                versionCopy.add(Objects.requireNonNull(version, "contract version"));
            }
            copy.put(contractId, Collections.unmodifiableSet(versionCopy));
        });
        this.supported = Collections.unmodifiableMap(copy);
    }

    @Override
    public boolean supports(String contractId, ContractVersion version) {
        if (contractId == null || contractId.isBlank() || version == null) {
            return false;
        }
        Set<ContractVersion> versions = supported.get(contractId);
        return versions != null && versions.contains(version);
    }

    /** Returns a deeply immutable snapshot of the configured registrations. */
    public Map<String, Set<ContractVersion>> registrations() {
        return supported;
    }
}
