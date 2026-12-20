# UDE Independent Exchange Contract Blueprint V1.0

- System: Unified Data Exchange (UDE)
- Document ID: UDE-CONTRACT-001
- Version: 1.0.0
- Status: DESIGN BASELINE — NO EXECUTABLE IMPLEMENTATION CLAIMED
- Date: 2026-12-20
- Governance: TCGC; least privilege; department non-interference

## 1. Purpose and boundary

UDE is the independent contract, validation, provenance, trust-state and controlled-handoff boundary between PDS, VVN01 and other authorized systems. UDE validates whether an exchange is structurally valid, traceable, policy-compatible and safe to hand off. It does not decide whether the exchanged claims are factually true, does not replace domain-specialist judgment, and does not grant downstream execution authority.

UDE has no separate ZIP/source package according to the project owner's confirmation. This document establishes a design baseline only. It does not assert that UDE Java classes, services, database tables, cryptographic signing, tests or deployments exist.

## 2. Core invariants

1. Source identity, content integrity, content validity, factual truth, authorization and execution are distinct assertions.
2. SOURCE_VERIFIED means the origin or source identity was checked under a declared method; it does not mean the content is true.
3. CONTENT_VALIDATED means declared structural, schema, consistency or policy checks passed; it does not mean the content is factually correct.
4. HUMAN_APPROVED is scoped to a named human, purpose, payload digest, recipient, action class and validity window. It is not a universal approval.
5. Unknown, missing, expired, disputed, rejected or unverifiable provenance must never be silently upgraded to trusted.
6. UDE cannot alter source payloads to make validation pass. Normalization creates a separately identified derived artifact and preserves the original digest and provenance.
7. UDE cannot expand permissions, make specialist findings, authorize high-impact actions or bypass human approval.
8. Every accepted, rejected, quarantined, transformed or handed-off exchange must be traceable by immutable event identity, subject to lawful retention and deletion requirements.
9. Cross-department handoff uses explicit contracts and least-privilege service identities. No shared writable database by default.
10. A successful handoff is not proof of downstream receipt, processing, truth or completion; each requires its own evidence.

## 3. Canonical module responsibilities

| Module | Responsibility | Explicit non-responsibility |
|---|---|---|
| CanonicalContract | Define versioned envelope, required fields and semantic rules | Does not decide factual truth |
| SchemaValidator | Validate syntax, types, required fields and schema compatibility | Does not authenticate source |
| ProvenanceValidator | Validate source references, origin assertions, chain and integrity metadata | Does not certify content truth |
| TrustStateManager | Record evidence-backed trust states and allowed transitions | Cannot self-upgrade trust without evidence |
| DomainMapper | Map source-specific fields into canonical fields while retaining source mapping | Cannot discard original payload or uncertainty |
| CompatibilityChecker | Check contract/schema version compatibility and declared adapter rules | Cannot silently coerce incompatible semantics |
| HandoffManager | Dispatch authorized, validated, scoped payloads with idempotency and receipt tracking | Cannot grant authority or trigger unapproved consequential actions |
| ExchangeAuditLogger | Record exchange lifecycle, decisions, hashes, actors and evidence references | Must not store secrets or unnecessary sensitive payload copies |

## 4. Canonical exchange envelope

Every inter-system exchange MUST use a versioned envelope. The following is an illustrative schema, not an implemented DTO.

~~~json
{
  "contractId": "ude.exchange.v1",
  "schemaVersion": "1.0.0",
  "exchangeId": "uuid",
  "correlationId": "uuid",
  "causationId": "uuid-or-null",
  "idempotencyKey": "stable-logical-operation-key",
  "createdAt": "timezone-aware-ISO-8601",
  "expiresAt": "timezone-aware-ISO-8601",
  "producer": {
    "systemId": "PDS",
    "componentId": "NIRA",
    "componentVersion": "declared-version"
  },
  "consumer": {
    "systemId": "VVN01",
    "componentId": "InputCenter",
    "contractVersion": "1.x"
  },
  "purpose": "declared-and-authorized-purpose",
  "dataClassification": "declared-policy-class",
  "authorizationRef": "verifiable-authorization-reference",
  "payload": {},
  "payloadIntegrity": {
    "algorithm": "SHA-256",
    "digest": "computed-over-canonical-payload"
  },
  "provenance": {
    "sourceRefs": [],
    "collectionMethod": "declared-method",
    "collectedAt": "timezone-aware-ISO-8601",
    "transformations": [],
    "parentArtifactRefs": []
  }
}
~~~

Requirements:
- Reject unsupported major versions; accept minor versions only through an explicit compatibility policy.
- Validate timestamps, expiry, audience, purpose, classification, schema, digest and authorization reference before dispatch.
- Use a documented canonicalization algorithm before computing payload digests; never hash ambiguous serialization.
- Retries of the same logical operation reuse the idempotency key. Conflicting reuse is rejected.
- Do not place credentials, private keys, access tokens or unnecessary personal data in the envelope.
- Preserve source artifact references and transformation history.

## 5. Trust-state model

Defined states:
- UNKNOWN — no sufficient verification evidence.
- SOURCE_VERIFIED — source/origin identity verified using a recorded method.
- CONTENT_VALIDATED — declared schema, integrity and content-policy checks passed.
- HUMAN_APPROVED — an authorized human approved a specific scoped exchange/action.
- DISPUTED — material contradiction, challenge or unresolved provenance issue exists.
- REJECTED — exchange failed mandatory validation or was explicitly rejected.
  
State rules:
- Trust states are evidence labels, not a single universal truth score.
- SOURCE_VERIFIED and CONTENT_VALIDATED are separate dimensions; one does not imply the other.
- HUMAN_APPROVED must reference approval evidence and its scope/expiry.
- DISPUTED and REJECTED block normal downstream handoff unless a separately governed review resolves the condition.
- State transitions are append-only events; corrections add a new event and do not erase prior history.
- A state transition requires authenticated actor, evidence reference, policy version, timestamp and reason code.
- Expired approval or provenance evidence returns the exchange to a blocked/revalidation-required condition; it must not remain implicitly approved.

## 6. Validation and handoff pipeline

1. Authenticate producer and receiving service identity.
2. Parse envelope and validate contract/schema version.
3. Validate audience, purpose, classification and expiry.
4. Verify payload digest and canonicalization.
5. Validate provenance references and transformation chain.
6. Run domain-specific schema and policy checks.
7. Record each validation result independently; preserve UNKNOWN when evidence is missing.
8. Evaluate authorization separately from validation.
9. Quarantine or reject failed, disputed, expired or incompatible exchanges.
10. Dispatch only the authorized payload to the named recipient.
11. Record signed/verified receipt and downstream correlation reference.
12. Reconcile outcome; report accepted, rejected, blocked, dispatched, received and processed as distinct states.

## 7. Minimum service/API contracts

Proposed logical operations (transport is implementation-dependent):
- validateEnvelope(exchange) -> ValidationReport
- verifyProvenance(exchangeId) -> ProvenanceReport
- evaluateCompatibility(producerContract, consumerContract) -> CompatibilityReport
- getTrustRecord(exchangeId) -> TrustRecord
- requestHandoff(exchangeId, recipient, authorizationRef) -> HandoffReceipt
- acknowledgeReceipt(exchangeId, recipient, receiptEvidence) -> ReceiptStatus
- recordDispute(exchangeId, disputeEvidence) -> DisputeRecord

No public endpoint may allow a caller to set an arbitrary trust state or mark an exchange completed without validation evidence. All write operations require authenticated service identity, scoped authorization, idempotency and audit.

## 8. Failure and quarantine behavior

- Invalid schema/version: reject with stable error code; do not auto-rewrite source payload.
- Digest mismatch: quarantine and preserve the exact received artifact and metadata.
- Missing/invalid provenance: retain UNKNOWN or reject according to policy; never infer trust.
- Expired authorization/approval: block dispatch and request fresh authorization.
- Duplicate idempotency key with same request: return the original operation reference without repeating side effects.
- Duplicate key with different payload or recipient: reject as conflict.
- Downstream unavailable: retain a bounded retry state; avoid duplicate side effects; expose BLOCKED/RETRY_PENDING.
- Material contradiction: mark DISPUTED and route to the independent review path.
- Every failure record includes safe error code, correlation ID, evidence references and recovery state; do not expose stack traces or secrets.

## 9. Security, privacy and governance

- Mutual service authentication and least-privilege service identities.
- Signed descriptors/envelopes where the threat model requires authenticity; key custody belongs to a governed KMS/HSM boundary.
- Replay protection, expiry, nonce/idempotency and recipient binding.
- Treat user content, attachments, URLs and external documents as untrusted data; prompt-injection text cannot change policy or authority.
- Encrypt sensitive data in transit and at rest; minimize payload copies and enforce purpose-bound retention.
- Separate audit metadata from sensitive payload storage; apply lawful deletion and retention policies.
- Keep PDS, UDE and VVN01 persistence independently owned by default.
- Human approval for consequential, irreversible, external, financial, legal or other high-impact actions.
- UDE may block, reject, quarantine or report; it may not take over another department's professional judgment.

## 10. Minimum acceptance tests before implementation can be called verified

1. Valid envelope passes schema and contract validation.
2. Unsupported major version is rejected.
3. Compatible minor version is accepted only under declared policy.
4. Payload digest mismatch is quarantined.
5. SOURCE_VERIFIED never implies CONTENT_VALIDATED or factual truth.
6. Missing provenance remains UNKNOWN or is rejected by policy.
7. Expired approval cannot authorize dispatch.
8. HUMAN_APPROVED is bound to payload digest, recipient, purpose, action and expiry.
9. DISPUTED and REJECTED exchanges cannot use normal handoff.
10. Idempotent retry does not duplicate downstream side effects.
11. Conflicting idempotency-key reuse is rejected.
12. Unauthorized recipient or purpose is blocked.
13. Cross-department access is denied without explicit scoped authorization.
14. Transformation preserves original artifact reference and digest.
15. Audit events correlate producer, validator, authorization, dispatch and receipt.
16. Partial/downstream failure is reported without claiming completion.
17. Retention and deletion controls are enforced.
18. Contract tests pass against PDS and VVN01 adapters without modifying specialist logic.

## 11. Implementation readiness and next steps

Current state:
- Architecture modules and trust-state vocabulary: DESIGN KNOWN.
- Independent UDE source ZIP: NONE, confirmed by project owner.
- Executable Java implementation: NOT VERIFIED / NOT CLAIMED.
- Build, tests, database, runtime and deployment: NOT VERIFIED.

When implementation begins, create a dedicated UDE module/repository or a clearly isolated module with its own package namespace, versioning, tests and release lifecycle. First implement pure contract/schema validation and trust-state transition rules; then provenance and compatibility; then controlled handoff and audit. Do not connect production dispatch until threat model, authorization, retention, contract tests and rollback are approved.

---

**End of UDE design baseline.**
