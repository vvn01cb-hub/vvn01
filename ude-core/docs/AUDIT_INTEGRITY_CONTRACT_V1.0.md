# UDE Audit Integrity Contract v1.0

## Domain representation

`ExchangeAuditEvent` records the event identity, exchange identity, event code, actor, timestamp and evidence reference. It intentionally excludes raw payload bytes and credentials.

`AuditChainLink` carries a positive sequence number, event identifier, previous-entry SHA-256 digest, current-entry SHA-256 digest and canonicalization version.

## Verification requirements for adapters

A production audit adapter MUST:

1. Canonicalize the complete event using a versioned, deterministic encoding.
2. Recompute each entry digest and verify it against the stored digest.
3. Verify that each entry references the immediately preceding entry digest and that sequence numbers are strictly increasing within the defined stream.
4. Protect the chain head against unauthorized replacement, truncation or rollback. Hash chaining alone does not prevent an attacker with write access from rewriting the entire chain.
5. Use access-controlled append-only storage and independently protected checkpoints or signed chain heads.
6. Record verification failures as security/audit incidents; never silently repair or discard conflicting history.
7. Keep audit retention, privacy minimization and legal holds explicit.

## Important limitation

The current domain objects validate field shape only. They do NOT calculate digests, verify chain continuity, sign checkpoints, enforce append-only storage, or prove tamper resistance. Those capabilities require a separately tested adapter and key-management design.
