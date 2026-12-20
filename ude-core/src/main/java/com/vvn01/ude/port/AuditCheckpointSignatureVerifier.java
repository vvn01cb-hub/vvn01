package com.vvn01.ude.port;

import com.vvn01.ude.audit.AuditChainCheckpoint;

/** Verifies checkpoint signatures using an externally managed trusted key set. */
public interface AuditCheckpointSignatureVerifier {
    boolean verify(AuditChainCheckpoint checkpoint);
}
