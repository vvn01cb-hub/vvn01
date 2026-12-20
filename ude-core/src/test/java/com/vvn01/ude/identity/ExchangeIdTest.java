package com.vvn01.ude.identity;

import static org.junit.jupiter.api.Assertions.*;
import com.vvn01.ude.common.DomainException;
import org.junit.jupiter.api.Test;

class ExchangeIdTest {
    @Test
    void acceptsBoundedNonBlankIdentifier() {
        assertEquals("exchange-1", new ExchangeId("exchange-1").value());
        assertEquals(128, new ExchangeId("x".repeat(128)).value().length());
    }

    @Test
    void rejectsNullBlankAndOversizedIdentifiers() {
        assertThrows(DomainException.class, () -> new ExchangeId(null));
        assertThrows(DomainException.class, () -> new ExchangeId(""));
        assertThrows(DomainException.class, () -> new ExchangeId("   "));
        assertThrows(DomainException.class, () -> new ExchangeId("x".repeat(129)));
    }
}
