package com.vvn01.ude.port;

/** Append-only audit adapter; implementations must reject mutation and deletion operations. */
public interface ExchangeAuditPort {
    void append(ExchangeAuditEvent event);
}
