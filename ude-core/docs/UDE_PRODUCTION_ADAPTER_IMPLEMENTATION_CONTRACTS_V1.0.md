# UDE Production Adapter Implementation Contracts v1.0

Status: **design contract; not an implemented adapter or deployment approval**.

Scope: this document constrains production adapters behind the existing UDE ports. It does not select a database, cloud, identity provider, transport, signature algorithm, canonicalization standard, or external trust vendor. UDE remains isolated on `ude/core-domain-v1.0`.

## 1. Global adapter rules

Every adapter MUST:

- Fail closed: unavailable, timed-out, malformed, ambiguous, stale, or unverifiable results MUST NOT be converted to PASS, VERIFIED, AUTHORIZED, or READY.
- Bind every result to the exact `exchangeId`, contract/schema version, purpose, producer, consumer, and relevant payload digest; reject cross-exchange result reuse.
- Enforce bounded input sizes, bounded execution time, explicit retry policy, and safe handling of duplicate requests.
- Avoid logging payload secrets, credentials, access tokens, private keys, or unnecessary personal data.
- Emit auditable decision metadata (adapter/version, evaluated time, correlation ID, result code) without treating logs as proof of the underlying claim.
- Keep read/assess operations separate from state-changing operations. A preflight PASS is not dispatch permission by itself.
- Preserve original evidence and append corrections/compensating records; do not silently overwrite accepted history.

## 2. Payload bytes and canonicalization

Applies to `PayloadIntegrityVerificationPort` and `CanonicalizationPort`.

A production implementation MUST:

1. Resolve the payload reference through an authenticated, access-controlled resolver. Treat the reference as an opaque locator, never as proof of source or integrity.
2. Enforce allow-listed storage schemes/hosts, tenant and object ownership checks, maximum byte size, content-type policy, and fetch timeouts. Prevent path traversal, SSRF, redirect escape, and credential forwarding across origins.
3. Resolve the exact canonicalization profile ID and version declared by the envelope. Unknown, deprecated, or ambiguous profiles fail closed.
4. Canonicalize the actual retrieved bytes deterministically; do not canonicalize descriptive metadata in place of payload bytes.
5. Recompute only the declared supported digest algorithm and compare using a constant-time comparison where applicable.
6. Bind the verification result to the immutable payload version/object generation and digest; re-fetch or verify the same immutable version before dispatch if storage can mutate.
7. Return false or a typed failure for missing bytes, profile mismatch, retrieval error, digest mismatch, or unsupported algorithm. Never accept a caller-provided “verified” flag.

Required tests: byte mutation, metadata-only substitution, object-version change, profile mismatch, unsupported algorithm, oversized payload, timeout, redirect/SSRF attempt, cross-tenant reference, digest mismatch, and deterministic repeatability.

**Open decision:** select and version the canonicalization standard/profile only after cross-system compatibility review. No standard is selected here.

## 3. Durable idempotency store

Applies to `HandoffIdempotencyStore`.

The adapter MUST atomically enforce the complete deduplication-key tuple and persist the first accepted claim plus its initial handoff state in one transaction. The uniqueness constraint MUST be enforced by the durable datastore, not by an in-process lock.

- Same complete key + same fingerprint: return the original handoff identity and current authoritative state; do not create a second handoff.
- Same complete key + different fingerprint: return conflict; preserve the original claim and evidence unchanged.
- Concurrent identical claims: exactly one first acceptance; all others observe the same accepted identity.
- Transaction failure or uncertain commit: return an indeterminate/failure result and require a read-after-recovery lookup; never assume no write occurred.
- Retention expiry MUST be explicit and must not silently reopen a key while a delivery, retry, dispute, or audit obligation remains active.
- Store timestamps in a trusted, consistent representation; do not use client clocks as the sole ordering authority.

Required tests: parallel claims, process restart, database failover, transaction rollback, uncertain commit, duplicate replay, fingerprint conflict, retention boundary, and recovery after partial failure.

**Open decisions:** database engine, transaction manager, retention period, and operational recovery policy.

## 4. Audit append store, checkpoint signing, and key custody

Applies to `ExchangeAuditPort`, `AuditCheckpointStore`, and `AuditCheckpointSignatureVerifier`.

- Audit events MUST be append-only to ordinary application identities. Corrections are new events linked to the event being corrected.
- Chain sequence allocation and append must be atomic per chain; concurrent writers must not create duplicate sequence numbers or forked accepted heads.
- Checkpoints MUST be stored independently from the primary event store and protected against unauthorized replacement, deletion, and rollback.
- The signer MUST sign the exact canonical bytes defined by `AuditCheckpointSigningPayload`; it MUST NOT sign an ad-hoc JSON serialization.
- Private signing keys MUST remain in an approved key-custody boundary, with least privilege, rotation, revocation, backup/recovery, and auditable key use. Application logs and source code must never contain private key material.
- Verification MUST validate key identity/trust status, signature, chain identity, sequence, head hash, and checkpoint freshness against the latest event timestamp.
- Missing checkpoint, stale checkpoint, unknown/revoked key, signature failure, store outage, or rollback suspicion MUST block the operation and raise a security event.

Required tests: event tampering, deletion, reordering, chain fork, sequence collision, checkpoint rollback, stale timestamp, revoked key, key rotation, signer outage, verifier outage, and independent-store outage.

**Open decisions:** signature algorithm, trusted time source, key custody product, checkpoint frequency, and independent storage location.

## 5. Provenance and source trust

Applies to `ProvenanceAssessmentPort` and the trust registry boundary.

A production provenance assessment MUST distinguish at least:

- Structural validity of provenance metadata.
- Authenticity of the source identity.
- Integrity/authenticity of each transformation record.
- Completeness of the declared parent/source chain.
- Whether the source or signing key was trusted and not revoked at the relevant event time.

A structurally valid `SourceReference` is not authenticated evidence. Source trust requires an independently governed registry and verifiable identity/signature or equivalent evidence. Trust status must be time-aware; current trust must not retroactively rewrite historical trust decisions.

Missing ancestors, unverifiable signatures, unknown collectors, revoked credentials, broken links, timestamp anomalies, or registry outage MUST produce a non-VERIFIED result. Do not infer truthfulness or factual accuracy merely from provenance verification.

Required tests: forged source ID, unknown collector, revoked source key, missing parent, modified transformation, duplicate source, out-of-order timestamps, registry outage, and historical trust-state lookup.

**Open decisions:** source registry owner, collector identity model, trust evidence format, revocation feed, and evidence retention.

## 6. Authorization and revocation

Applies to `AuthorizationPolicyPort` and `ScopedApproval`.

The policy adapter MUST independently validate issuer authenticity, approver identity and authority, approval status, revocation, purpose, recipient, action class, payload digest, validity interval, and replay scope.

- Approval IDs are references, not credentials.
- Approval scope must bind to the exact exchange and payload digest.
- Revocation and expiry are checked at the time of the protected action, not only when an approval object was first read.
- High-impact or legally consequential actions may require dual control or additional human approval under the governing policy.
- A policy provider timeout, unknown identity, stale revocation state, malformed approval, or ambiguous scope MUST deny authorization.
- A successful preflight authorization result is time-bounded evidence; the dispatch boundary must revalidate if the approval can be revoked between preflight and dispatch.

Required tests: wrong issuer, wrong approver role, wrong purpose, wrong recipient, changed digest, expired approval, revoked approval, replay to another exchange, stale revocation cache, provider outage, and dual-control failure.

**Open decisions:** identity provider, approval issuer, policy owner, revocation source, and dual-control policy.

## 7. Transport and receipt semantics

Applies to `HandoffGateway`.

The gateway MUST authenticate both endpoints, bind the authenticated receiver to `consumerSystemId`, protect confidentiality and integrity in transit, and preserve the envelope identity and digest across transport.

- Delivery is assumed **at-least-once** unless a separately reviewed transport contract proves otherwise. Do not claim exactly-once delivery.
- Receiver-side idempotency is mandatory and must use the same agreed deduplication identity/fingerprint semantics.
- A receipt MUST be verifiable and distinguish accepted-for-processing from processing-completed. A transport acknowledgement is not proof that the receiver completed business processing.
- Timeouts and lost responses are ambiguous outcomes. Retry only with the same idempotency identity; query receiver status where supported.
- A gateway MUST NOT dispatch merely because an envelope decoded successfully. The caller must enforce preflight, current authorization, idempotency claim, and governance approval before invoking dispatch.
- Partial delivery, receiver outage, invalid receipt, identity mismatch, and uncertain completion must remain visible as unresolved states, not be marked successful.

Required tests: duplicate delivery, response loss after receiver acceptance, timeout, receiver identity mismatch, altered envelope, invalid receipt, partial outage, retry after restart, and receiver status reconciliation.

**Open decisions:** transport protocol, endpoint identity mechanism, receipt format, retry/backoff policy, and receiver status-query capability.

## 8. Cross-cutting release gates

No production adapter is accepted until all applicable conditions are met:

1. Port-to-adapter mapping and ownership are documented.
2. Threat model and data classification are approved.
3. Positive, negative, concurrency, timeout, restart, replay, and recovery tests pass.
4. Secrets/key handling and dependency/container scans are reviewed.
5. Observability avoids sensitive payload disclosure and provides actionable security alerts.
6. Operational runbooks cover outage, revocation, rollback, key rotation, data recovery, and incident preservation.
7. Java 17 CI passes on the exact release commit.
8. Human governance approval is recorded before production integration or deployment.

## 9. Explicit non-claims

This contract pack does not mean any external adapter exists, any source is trusted, any approval is valid, any payload has been retrieved, any database is durable, any transport has been exercised, or any production deployment is ready. **Designed != implemented != tested != security-reviewed != integrated != deployed.**
