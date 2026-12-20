# UDE Handoff Idempotency Contract v1.0

## Purpose

Prevent a retry of the same logical handoff from being treated as a new handoff by a receiving adapter. This contract is framework- and storage-neutral.

## Deduplication identity

The domain value `HandoffDeduplicationKey` consists of:

- `exchangeId`: stable UDE exchange identity;
- `recipientSystemId`: the intended receiving system;
- `idempotencyKey`: caller-supplied stable key for the logical handoff request.

All three fields participate in equality. Reusing the same key for a different exchange or recipient is a different identity.

## Required adapter behavior

A production adapter MUST:

1. Enforce uniqueness for the complete three-field tuple in durable storage using an atomic unique constraint or equivalent compare-and-set operation.
2. On first acceptance, persist the deduplication identity and the initial handoff/receipt state atomically.
3. On a duplicate request, return the existing handoff reference and current state; it MUST NOT dispatch the same logical operation again.
4. Reject reuse of an existing tuple when the immutable request fingerprint differs. Record a conflict event without overwriting the original request.
5. Keep receipt confirmation separate from downstream processing completion. A transport receipt alone MUST NOT be reported as successful processing.
6. Define retention and expiry according to the receiving system's replay window and legal/data-retention requirements. Expired keys MUST NOT silently permit unsafe replay of an operation whose effects may still exist.

## Transaction and side-effect boundary

A durable inbox/outbox or equivalent transactional pattern is required when database state and external dispatch cannot share one transaction. The adapter must document its delivery semantics (for example, at-least-once transport with idempotent receiver behavior). The domain key alone does NOT guarantee exactly-once execution.

## Security and governance

- Do not put credentials, personal data, or raw payloads in the idempotency key.
- Bind the key to the authenticated sender, authorized recipient, purpose, and immutable request fingerprint in the adapter policy.
- Duplicate/conflict decisions must be auditable.
- Retry handling must not bypass preflight, authorization, quarantine, or revocation checks.
- No adapter may infer permission from possession of an idempotency key.

## Current implementation boundary

The core now provides the immutable deduplication key, SHA-256 request-fingerprint value, claim request/result models, and a `HandoffIdempotencyStore` port. `HandoffIdempotencyService` delegates a claim to that port and fails closed if no decision is returned. The port contract requires atomic uniqueness over the complete tuple, persistence of first acceptance and initial state in one transaction, reuse of the existing handoff for an identical fingerprint, and a non-mutating conflict result for a changed fingerprint. No concrete durable store, database uniqueness constraint, transactional inbox/outbox, process-restart replay detection, receipt persistence, or dispatch adapter is implemented yet. The service itself does not guarantee atomicity; the concrete store must provide it.
