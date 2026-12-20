package com.vvn01.ude.common;

/** Safe, stable domain failure; never include secrets or raw payload data. */
public final class DomainException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;
    private final String code;

    public DomainException(String code, String message) {
        super(message);
        if (code == null || code.isBlank()) throw new IllegalArgumentException("code is required");
        this.code = code;
    }

    public String code() { return code; }
}
