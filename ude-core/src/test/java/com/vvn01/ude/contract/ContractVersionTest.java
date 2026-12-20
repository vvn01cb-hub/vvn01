package com.vvn01.ude.contract;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ContractVersionTest {
    @Test
    void acceptsSemanticVersion() {
        assertEquals("1.2.3", new ContractVersion("1.2.3").value());
        assertEquals("2.0.0-rc.1+build.7", new ContractVersion("2.0.0-rc.1+build.7").value());
    }

    @Test
    void rejectsMalformedVersion() {
        assertThrows(IllegalArgumentException.class, () -> new ContractVersion("1.2"));
        assertThrows(IllegalArgumentException.class, () -> new ContractVersion("01.2.3"));
    }
}
