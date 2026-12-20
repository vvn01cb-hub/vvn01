# UDE Persistence Adapter Acceptance Contract v1.0

## Status and scope

This document defines storage-neutral acceptance requirements for production adapters implementing `ExchangeAuditPort`, `AuditCheckpointStore`, `QuarantineRepository`, and `HandoffIdempotencyStore`. It does not select a database, message broker, cloud provider, transaction manager, or deployment topology. Those decisions remain open until operational and ownership requirements are supplied.

A port implementation is not production-ready merely because it compiles or passes in-memory unit tests. Each adapter must demonstrate the persistence, concurrency, recovery, and security properties below against its actual backing service.

## Common requirements

1. **Durability:** after a successful write response, data survives process termination and the documented failure/recovery scenario.
2. **Atomicity:** each documented multi-record state change is committed as one transaction, or uses a documented inbox/outbox or saga with explicit intermediate states and compensating/reconciliation behavior.
3. **Concurrency:** concurrent writers cannot allocate duplicate audit sequence numbers, overwrite a newer quarantine version, or accept the same idempotency tuple twice.
4. **No silent overwrite:** immutable records and historical audit entries cannot be replaced or deleted through ordinary application operations.
5. **Fail-closed behavior:** timeout, unavailable storage, ambiguous commit outcome, stale version, or integrity conflict must not be interpreted as success or authorization.
6. **Least privilege:** append, read, checkpoint administration, quarantine resolution, and key administration use separately scoped permissions where supported.
7. **Observability:** rejected writes, integrity failures, stale-version conflicts, unavailable dependencies, and recovery actions produce security-relevant operational records without exposing credentials or raw sensitive payloads.
8. **Recovery:** backup restore and disaster recovery procedures must preserve audit sequence continuity, quarantine custody history, and idempotency replay protections.

## Exchange audit adapter

The implementation MUST:

- append an event and its chain link atomically;
- allocate a unique, strictly increasing sequence under concurrent writers;
- reject duplicate event IDs and conflicting retries without rewriting an existing event;
- verify the prior chain head before appending;
- ensure an acknowledged append is readable after process restart;
- deny update/delete/truncate operations to the runtime identity;
- detect a missing, reordered, or modified entry during verification;
- document how an uncertain commit is reconciled before retrying.

Acceptance tests MUST include concurrent append attempts, duplicate event IDs, process restart, storage timeout before commit, timeout after an ambiguous commit, attempted mutation/deletion, and corrupted or truncated history.

## Checkpoint store and signer integration

The checkpoint store MUST use an anti-rollback anchor independent of the audit-chain storage's administrative and failure domain. Returning a valid but stale signed checkpoint is a failure, even if its signature is cryptographically valid.

The implementation MUST:

- reject checkpoint sequence regression and same-sequence/different-head replacement;
- atomically advance the latest checkpoint only when the new sequence is greater and its chain head is verified;
- retain enough key metadata to validate historical checkpoints across key rotation;
- define key activation, retirement, revocation, compromise response, and recovery;
- fail closed when the anchor or trusted-key service is unavailable.

Acceptance tests MUST cover stale checkpoint replay, coordinated restore of an older database snapshot, same-sequence replacement, key rotation, revoked keys, unavailable anchor, and interrupted checkpoint advancement.

## Quarantine repository and release transaction

The implementation MUST:

- store immutable quarantine versions with explicit version identifiers;
- use compare-and-set or equivalent concurrency control for state transitions;
- preserve every custody event and artifact digest reference;
- bind release approval to the exact quarantine ID, version, and preserved artifact digest;
- verify authenticated actor identity and explicit release permission outside the domain reason-code convention;
- atomically persist the approved state transition and corresponding audit event, or use a recoverable outbox workflow that cannot expose a released state without its audit record;
- reject stale approval, stale version, duplicate transition, and any transition from a terminal state.

Acceptance tests MUST cover concurrent reviewers, stale approval, digest substitution, identity/authorization outage, audit-write failure, ambiguous commit, attempted history deletion, and restore from backup.

## Handoff idempotency store

The implementation MUST enforce a durable unique constraint over the complete `(exchangeId, recipientSystemId, idempotencyKey)` tuple and bind it to the immutable request fingerprint.

Acceptance tests MUST cover simultaneous identical claims, simultaneous conflicting fingerprints, restart and retry, duplicate dispatch prevention, expired-key replay, and ambiguous commit reconciliation. A transport receipt MUST remain distinct from downstream processing completion.

## Cross-boundary transaction policy

Where quarantine release, audit append, and handoff dispatch span multiple systems, do not claim a distributed atomic transaction unless the selected infrastructure actually provides one. Prefer a documented transactional outbox/inbox or state machine with durable pending states, idempotent consumers, reconciliation, and explicit operator recovery. No external dispatch may occur before the durable authorization and preflight decision is recorded.

## Release gate

A production adapter may be approved only after:

- the concrete technology and trust boundaries are documented;
- schema/migrations and rollback strategy are reviewed;
- integration and fault-injection tests pass against the real service;
- concurrency tests pass at the expected workload;
- access-control and backup/restore procedures are exercised;
- security review covers secrets, key management, retention, privacy, and incident response;
- the adapter is composed into a runtime with health checks and fail-closed dependency handling.

Passing core unit tests alone is not sufficient evidence for this release gate.
