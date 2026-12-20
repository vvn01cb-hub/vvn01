package com.vvn01.ude.contract;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ImmutableContractRegistryTest {
    @Test
    void supportsOnlyExactRegisteredContractAndVersion() {
        var registry = new ImmutableContractRegistry(Map.of(
                "payments.transfer", Set.of(new ContractVersion("1.0.0"),
                        new ContractVersion("1.1.0"))));

        assertTrue(registry.supports("payments.transfer", new ContractVersion("1.0.0")));
        assertTrue(registry.supports("payments.transfer", new ContractVersion("1.1.0")));
        assertFalse(registry.supports("payments.transfer", new ContractVersion("2.0.0")));
        assertFalse(registry.supports("payments.refund", new ContractVersion("1.0.0")));
    }

    @Test
    void defensivelyCopiesInputMapAndVersionSets() {
        Set<ContractVersion> versions = new HashSet<>();
        versions.add(new ContractVersion("1.0.0"));
        Map<String, Set<ContractVersion>> source = new HashMap<>();
        source.put("orders.create", versions);

        var registry = new ImmutableContractRegistry(source);
        versions.add(new ContractVersion("9.9.9"));
        source.clear();

        assertTrue(registry.supports("orders.create", new ContractVersion("1.0.0")));
        assertFalse(registry.supports("orders.create", new ContractVersion("9.9.9")));
    }

    @Test
    void exposedSnapshotIsDeeplyImmutable() {
        var registry = new ImmutableContractRegistry(Map.of(
                "orders.create", Set.of(new ContractVersion("1.0.0"))));

        assertThrows(UnsupportedOperationException.class,
                () -> registry.registrations().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> registry.registrations().get("orders.create")
                        .add(new ContractVersion("2.0.0")));
    }

    @Test
    void rejectsInvalidRegistrations() {
        assertThrows(IllegalArgumentException.class,
                () -> new ImmutableContractRegistry(Map.of("", Set.of(new ContractVersion("1.0.0")))));
        assertThrows(IllegalArgumentException.class,
                () -> new ImmutableContractRegistry(Map.of("empty.contract", Set.of())));
        assertThrows(NullPointerException.class,
                () -> new ImmutableContractRegistry(null));
    }

    @Test
    void unknownOrMalformedLookupFailsClosed() {
        var registry = new ImmutableContractRegistry(Map.of(
                "orders.create", Set.of(new ContractVersion("1.0.0"))));

        assertFalse(registry.supports(null, new ContractVersion("1.0.0")));
        assertFalse(registry.supports(" ", new ContractVersion("1.0.0")));
        assertFalse(registry.supports("orders.create", null));
    }
}
