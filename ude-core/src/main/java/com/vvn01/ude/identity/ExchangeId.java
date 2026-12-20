package com.vvn01.ude.identity;

import com.vvn01.ude.common.DomainException;

public record ExchangeId(String value) {
    public ExchangeId {
        if (value == null || value.isBlank() || value.length() > 128) {
            throw new DomainException("UDE-DOM-001", "ExchangeId must be 1..128 non-blank characters");
        }
    }
}
