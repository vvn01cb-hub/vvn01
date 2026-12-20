package com.vvn01.ude.audit;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Versioned deterministic bytes that an external signer and verifier MUST
 * use for an AuditChainCheckpoint signature.
 */
public final class AuditCheckpointSigningPayload {
    public static final String VERSION = "UDE_AUDIT_CHECKPOINT_V1";

    private AuditCheckpointSigningPayload() { }

    public static byte[] canonicalBytes(AuditChainCheckpoint checkpoint) {
        Objects.requireNonNull(checkpoint, "checkpoint");
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                writeString(out, VERSION);
                out.writeLong(checkpoint.sequence());
                writeString(out, checkpoint.chainHeadHash());
                writeString(out, checkpoint.keyId());
                writeString(out, checkpoint.signedAt().toString());
            }
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException(
                    "In-memory checkpoint canonicalization failed", impossible);
        }
    }

    private static void writeString(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        out.writeInt(encoded.length);
        out.write(encoded);
    }
}
