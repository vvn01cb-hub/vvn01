package com.vvn01.ude.port;

import com.vvn01.ude.audit.AuditChainCheckpoint;

/**
 * Supplies the independently protected latest checkpoint for one audit chain.
 * The backing store must prevent unauthorized replacement and rollback.
 */
public interface AuditCheckpointStore {
    AuditChainCheckpoint latestCheckpoint();
}
