# UDE P0 Durable Adapter Delivery Plan V1.1

**Status:** Source-audited implementation plan; no persistence technology, external service, database, key store, or production adapter selected or created.
**Branch:** `work/pds-ude-parallel-remediation-2026-12-20`
**Audited baseline:** `325b456a28880549e1fb0c1d517f59c66ac35239`

## 1. Current implementation boundary

The UDE core defines the following ports but does not provide production-capable adapters:
- `ExchangeAuditPort`
- `AuditCheckpointStore`
- `AuditCheckpointSignatureVerifier`
- `HandoffIdempotencyStore`
- `HandoffGateway`
- `QuarantineRepository`

`HandoffIdempotencyService` is orchestration only; atomicity and durability belong to the store adapter. The existing UDE modules declare Java 17, JUnit and JSON-related dependencies; no persistence framework/database driver or transport/key-management integration is currently declared in the inspected POM files.

## 2. Delivery order and contracts

### P0-A — audit append and checkpoint integrity
1. Define a versioned audit event envelope: event ID, chain ID, tenant/security scope, actor/service identity, event type, schema version, timestamp, canonical payload digest, previous link digest, current link digest, policy version and provenance.
2. Define append semantics: append-only, monotonic sequence, unique event identity, atomic chain-head advancement, no update/delete API, transaction outcome unambiguous.
3. Store a signed checkpoint/head independently from the event store. A checkpoint must bind chain ID, sequence, head digest, schema/profile version, signing-key ID, creation time and signature.
4. Verify checkpoint signature against a trusted, externally managed key set; unknown, revoked, expired or unavailable key status fails closed.
5. Detect tail deletion, rollback, fork, replay and checkpoint replacement. A hash chain without independently protected checkpoint cannot satisfy this gate.

### P0-B — idempotent handoff claim
1. Enforce a unique composite key over the full approved deduplication tuple (tenant/scope, sender, recipient, contract, idempotency key).
2. Persist request fingerprint, initial state and first-accepted timestamp atomically with the unique claim.
3. Same key + same fingerprint returns the original handoff; same key + different fingerprint returns conflict without overwriting.
4. Test simultaneous claims, process restart, transaction rollback, lost response/retry and retention expiry.
5. A missing store, timeout or ambiguous commit must block dispatch until reconciliation.

### P0-C — quarantine custody
1. Persist immutable quarantine snapshot, source event, reason, policy version, content digest, custody transitions, actor identity, access audit and retention/legal-hold metadata.
2. Enforce append-only custody history and least-privilege access; quarantine release/replay requires independent authorization.
3. Test tampering, duplicate IDs, unauthorized read/release, retention boundaries, backup/restore and recovery.
4. No automatic deletion or release after adapter outage.

### P0-D — authenticated transport
1. Define recipient identity, mutual authentication, authorization scope, request signing, replay protection, timeouts and bounded payload handling.
2. Receipt must bind request ID, payload digest, recipient identity, accepted/rejected state, timestamp, protocol version and verifiable signature or trusted channel evidence.
3. Treat timeout as UNKNOWN, not success; reconcile before retry to avoid duplicate external effects.
4. No transport connector is to be enabled until endpoint ownership, credentials, scopes, data classification and user approval are established.

## 3. Adapter/module design constraints

- Keep domain ports and policy in `ude-core`; concrete adapters belong in a separate adapter module.
- Keep UDE storage, keys, CI and test configuration independent from VVN01.
- Prefer standard JDBC/DataSource boundary for relational persistence if later approved; database product, driver, schema, deployment topology and backup policy remain NEEDS_DECISION.
- Key custody must be external to application source/config; do not store private signing keys in repository, application properties, ordinary database tables or test fixtures.
- Do not introduce an in-memory adapter and label it durable.
- Do not treat a local test fake as production transport, trusted identity or key management.

## 4. Required acceptance evidence

- Unit tests for canonical event encoding, chain links, state transitions, conflict semantics and fail-closed behavior.
- Database integration tests for atomic append, uniqueness, transaction rollback, concurrent claims, restart and recovery.
- Security tests for tenant isolation, least privilege, unauthorized mutation/deletion, key rotation/revocation and audit access.
- Fault-injection tests for storage outage, checkpoint outage, key-service outage, network timeout, duplicate delivery, partial commit and recovery.
- Exact commit SHA, Java version, Maven command, complete test report and CI run must be recorded. No test status is inferred from source presence.

## 5. External resources and decisions still required

| Resource/decision | Purpose | Necessity | Phase | Alternatives | Cost/license | Permission/security risk | Current status |
|---|---|---|---|---|---|---|---|
| Relational database choice | Durable audit, idempotency and quarantine metadata | Required for production durability | Adapter implementation | Existing approved isolated DB if available; otherwise compare PostgreSQL-compatible options | Unknown until selected | Separate UDE credentials, network, backups, tenant isolation | Not selected; no DB created |
| Key-management service/HSM | Checkpoint signing and verification trust | Required for production key custody | Security adapter | Approved managed KMS or HSM | Unknown; may be paid | Key access, rotation, recovery, signer separation | Not connected |
| Authenticated transport endpoint | Cross-system handoff | Required for live dispatch | Integration stage | Queue/API/gateway selected by recipient contract | Unknown | Data disclosure, recipient authenticity, replay, duplicate side effects | Not selected |
| CI database test service | Repeatable adapter integration tests | Required once persistence adapter exists | Verification | Ephemeral CI service/container | Usage/licensing unknown | Isolated disposable credentials/data | Not configured |

## 6. Explicit not-done list

- No production database or schema created.
- No production KMS/HSM or key material created or connected.
- No live handoff endpoint or external credential configured.
- No durable adapter claimed as implemented.
- No original UDE branch modified or merged.
