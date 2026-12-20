# UDE Audit Integrity Contract v1.0

## Domain representation

`ExchangeAuditEvent` records the event identity, exchange identity, event code, actor, timestamp and evidence reference. It intentionally excludes raw payload bytes and credentials.

`AuditChainLink` carries a positive sequence number, event identifier, previous-entry SHA-256 digest, current-entry SHA-256 digest and canonicalization version.

## Implemented deterministic chain calculation

`AuditChainIntegrityService` implements the in-process hash calculation and verification for one complete chain segment:

- Canonicalization identifier: `SHA-256/UDE_AUDIT_EVENT_V1`.
- First entry sequence: `1`.
- Genesis previous hash: 64 lowercase zero characters.
- Canonical bytes use a fixed field order and UTF-8 length-prefixed strings, with the sequence encoded as a 64-bit integer.
- The hashed fields are sequence, canonicalization identifier, previous hash, event ID, exchange ID, event code, actor ID, event timestamp and evidence reference.
- SHA-256 output is lowercase hexadecimal.
- Verification checks event/link count, event identity, unique event IDs, exact sequence, previous-hash continuity, canonicalization version and recomputed entry hash.
- Digest comparison uses `MessageDigest.isEqual`.

This deterministic format is versioned. Any change to field order, encoding, timestamp representation or included fields requires a new canonicalization version and compatibility tests.

## Signed checkpoint verification SPI

The core also defines:

- `AuditChainCheckpoint`: sequence, lowercase SHA-256 chain-head hash, key identifier, signing time and defensively copied signature bytes.
- `AuditCheckpointStore`: returns the latest checkpoint from an independently protected store.
- `AuditCheckpointSignatureVerifier`: verifies the checkpoint against an externally managed trusted key set.
- `AuditCheckpointSigningPayload`: defines the exact signature input as version `UDE_AUDIT_CHECKPOINT_V1`, sequence (64-bit integer), chain-head hash, key ID and signing timestamp, encoded with UTF-8 length-prefixed strings. The signature bytes are excluded from the signed payload. Signers and verifiers MUST use these exact bytes.
- Checkpoint freshness is compared against the maximum event timestamp in the supplied chain, not merely the final sequence entry.
- `AuditChainCheckpointVerifier`: verifies the supplied complete chain, verifies the checkpoint signature, requires the supplied chain head sequence/hash to equal the latest checkpoint, and rejects a checkpoint signed before the latest event. Checkpoint-store or signature-verifier runtime failures return verification failure.

These are ports and verification orchestration only. No concrete key provider, signature algorithm, checkpoint signer, protected checkpoint store or rotation implementation is included. Anti-rollback protection is only as strong as the independent checkpoint store and trusted-key implementation.

## Required production adapter protections

A production audit adapter MUST:

1. Persist events and links in access-controlled append-only storage.
2. Verify each stored entry and the chain continuity before relying on it.
3. Protect the chain head against unauthorized replacement, truncation or rollback. Hash chaining alone does not prevent an attacker with write access from rewriting the entire chain.
4. Store independently protected checkpoints or signed chain heads, with key management and rotation policy.
5. Record verification failures as security/audit incidents; never silently repair or discard conflicting history.
6. Keep audit retention, privacy minimization and legal holds explicit.
7. Define concurrency and atomic sequence allocation for multiple writers.

## Important limitations

The current service verifies only the chain segment supplied to it, and expects that segment to begin at sequence 1 with the genesis hash. It cannot detect deletion of a valid suffix or whole-chain rollback without an independently protected checkpoint or signed chain head.

The hash service does NOT provide persistent append-only storage, access control, checkpoint signing, trusted timestamps, key management or distributed concurrent-writer coordination. The checkpoint verifier can validate a supplied signature through its port, but does not create or securely store checkpoints. These components are not proof of tamper resistance without production adapters and independent controls.
