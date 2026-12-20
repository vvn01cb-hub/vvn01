# UDE Core Domain Model Specification V1.0

- Document ID: UDE-DOMAIN-003
- Version: 1.0.0
- Status: IMPLEMENTATION SPECIFICATION — NO RUNTIME IMPLEMENTATION CLAIMED
- Date: 2026-12-20
- Target: Java 17+
- Depends on: UDE-CONTRACT-001, UDE-JAVA-002
- Governance: TCGC; least privilege; provenance preservation; fail-closed handoff

## 1. Scope

This specification defines the minimum immutable domain model for the first UDE implementation increment. It is deliberately framework-neutral: no Spring annotations, database entities, transport DTO assumptions, or cryptographic provider dependencies belong in the domain layer.

The domain model represents exchange assertions and evidence. It does not establish factual truth, grant authority, or decide downstream specialist outcomes.

## 2. Package and dependency rules

Base package: `com.vvn01.ude`.

Suggested domain packages:
- `contract`: envelope, contract descriptor and version.
- `identity`: exchange, correlation, producer and recipient identifiers.
- `provenance`: source references and transformation records.
- `integrity`: digest metadata.
- `validation`: validation reports and issues.
- `trust`: trust dimensions, state and transition evidence.
- `authorization`: scoped authorization reference and decision.
- `handoff`: handoff request, receipt and lifecycle.
- `quarantine`: quarantine record and resolution.
- `common`: validated value objects and domain errors.

Dependency direction is inward only. Domain packages must not depend on Spring Boot, JPA, HTTP clients, database drivers, filesystem APIs or concrete cryptography libraries.

## 3. Identifier and version value objects

Use validated value objects instead of passing unvalidated strings throughout the domain.

| Type | Required invariant |
|---|---|
| ExchangeId | Non-null, non-blank, bounded length; stable and unique |
| CorrelationId | Non-null, non-blank; links related operations |
| CausationId | Optional reference to a preceding event |
| IdempotencyKey | Non-null, non-blank; bounded length; scoped to producer and operation |
| SystemId | Non-null, normalized identifier from an allow-listed registry |
| ComponentId | Non-null, normalized component identifier |
| ContractId | Non-null, stable contract identifier |
| ContractVersion | Semantic version; reject malformed values |
| PurposeCode | Non-null controlled vocabulary; no free-form authority |
| ClassificationCode | Non-null controlled vocabulary resolved by policy |
| AuthorizationRef | Opaque reference to independently verifiable authorization evidence |

Do not place credentials, access tokens, private keys or raw secrets in identifiers.

## 4. Core model inventory

### 4.1 ExchangeEnvelope

Required fields:
- contractId and schemaVersion
- exchangeId, correlationId, optional causationId
- idempotencyKey
- createdAt and expiresAt as offset-aware instants
- producer and consumer identities
- declared purpose and data classification
- authorizationRef
- payload reference or immutable payload value
- payload integrity metadata
- provenance metadata

Invariants:
- expiresAt must be later than createdAt.
- producer and consumer must be distinct valid service identities unless an explicitly governed loopback use case exists.
- payload digest must be computed over a documented canonical representation.
- the envelope is immutable after acceptance; corrections create a new exchange or derived artifact.
- payload size and nesting limits are policy-configured to prevent resource exhaustion.

### 4.2 PayloadIntegrity

Fields:
- algorithm identifier
- digest bytes or normalized digest string
- canonicalization profile identifier
- digest creation time

The algorithm and canonicalization profile must be allow-listed. A digest proves byte/content identity under the selected canonicalization process, not origin or factual truth.

### 4.3 ProvenanceMetadata

Fields:
- one or more SourceReference values
- collection method code
- collectedAt timestamp
- ordered TransformationRecord list
- parent artifact references

A missing source reference must remain explicitly unknown. Transformation history is append-only and must identify the actor/process, operation, time, input digest and output digest.

### 4.4 ValidationReport and ValidationIssue

ValidationReport fields:
- exchangeId
- validation run ID
- overall outcome: PASS, FAIL, INCONCLUSIVE, or NOT_RUN
- immutable list of issues
- validator identity and version
- evaluatedAt
- policy and schema version references

ValidationIssue fields:
- stable issue code
- severity: INFO, WARNING, ERROR, BLOCKER
- safe description
- field/path reference where available
- evidence reference

A report is an observation from a named validator version, not a universal guarantee.

### 4.5 ProvenanceReport

Fields:
- exchangeId
- source verification outcome
- chain completeness outcome
- integrity outcome
- method and verifier version
- evidence references
- limitations and unresolved items

Use explicit outcomes such as VERIFIED, NOT_VERIFIED, INCOMPLETE, DISPUTED and NOT_APPLICABLE. Never collapse missing evidence into VERIFIED.

### 4.6 TrustRecord

Trust is represented as independent dimensions, not a single numeric score:
- sourceIdentityState
- contentValidationState
- authorizationState
- disputeState
- humanApprovalState

Each dimension includes evidence references, policy version, actor, timestamp and expiry where applicable. The six labels UNKNOWN, SOURCE_VERIFIED, CONTENT_VALIDATED, HUMAN_APPROVED, DISPUTED and REJECTED remain event/state labels with the semantics defined in UDE-CONTRACT-001; they are not a linear ladder.

### 4.7 ScopedApproval

Required scope:
- approving human identity
- purpose
- payload digest
- recipient
- action class
- approvedAt and expiresAt
- policy version
- approval evidence reference

Approval is invalid if any scoped field differs from the requested handoff or if the approval expires or is revoked.

### 4.8 HandoffReceipt

Lifecycle states:
- VALIDATION_PENDING
- BLOCKED
- REJECTED
- QUARANTINED
- DISPATCH_PENDING
- DISPATCHED
- RECEIPT_CONFIRMED
- PROCESSING_CONFIRMED
- PROCESSING_FAILED
- EXPIRED
- CANCELLED

Each transition records prior state, new state, event time, actor/service identity, reason code and evidence reference. DISPATCHED does not imply RECEIPT_CONFIRMED; receipt does not imply PROCESSING_CONFIRMED.

### 4.9 QuarantineRecord

Fields:
- quarantine ID and exchange ID
- reason code and triggering validation references
- preserved artifact reference and digest
- custody events
- state: OPEN, UNDER_REVIEW, RELEASED, REJECTED, EXPIRED
- resolution actor, evidence and timestamp where resolved

Quarantine must preserve evidence integrity while applying data minimization and lawful retention/deletion rules.

## 5. Java 17 modelling guidance

- Prefer Java records for immutable value objects and result types where validation is straightforward.
- Use final classes when defensive copying, complex invariants or controlled construction is required.
- Copy mutable collections on construction and expose unmodifiable views.
- Do not expose mutable byte arrays; clone on input and output or use an immutable byte wrapper.
- Use `Instant` for normalized event time and retain original offset/time-zone evidence only where required.
- Use enums only for closed internal states; use validated code value objects for externally extensible vocabularies.
- Avoid Java native serialization for exchange payloads.
- Avoid Lombok in the first domain increment to keep generated behavior and build requirements explicit.
- Do not embed persistence annotations in domain objects.

## 6. State transition policy

All transitions must be validated by a domain policy/service and recorded as immutable events. The caller must not directly set a terminal trust or handoff state.

Examples:
- UNKNOWN → SOURCE_VERIFIED only with source-verification evidence.
- UNKNOWN → CONTENT_VALIDATED only with a successful content/schema validation report.
- Any active trust state → DISPUTED when a material, evidence-backed challenge is recorded.
- DISPUTED → resolved state only through a governed review event with supporting evidence.
- Any approval → expired/revoked when scope expires or revocation evidence is received.
- DISPATCH_PENDING → DISPATCHED only after the recipient gateway confirms dispatch.
- DISPATCHED → RECEIPT_CONFIRMED only with verifiable recipient receipt evidence.

Illegal transitions must return a stable domain error and must not partially persist state.

## 7. Domain error catalogue

| Code | Meaning |
|---|---|
| UDE-DOM-001 | Required identifier missing or malformed |
| UDE-DOM-002 | Invalid time range |
| UDE-DOM-003 | Unsupported contract version |
| UDE-DOM-004 | Payload integrity metadata invalid |
| UDE-DOM-005 | Provenance evidence incomplete |
| UDE-DOM-006 | Invalid trust-state transition |
| UDE-DOM-007 | Approval scope mismatch |
| UDE-DOM-008 | Approval expired or revoked |
| UDE-DOM-009 | Invalid handoff lifecycle transition |
| UDE-DOM-010 | Quarantine resolution lacks required evidence |

Errors must be safe for callers and must not contain secrets or raw sensitive payload data.

## 8. Required domain tests

- Every identifier rejects null, blank and over-limit values.
- ContractVersion accepts supported semantic versions and rejects malformed versions.
- ExchangeEnvelope rejects invalid time ranges and missing mandatory references.
- Collection inputs are defensively copied.
- Mutable byte-array inputs/outputs cannot mutate stored integrity metadata.
- Payload digest metadata requires an allowed algorithm and canonicalization profile.
- Missing provenance remains INCOMPLETE/NOT_VERIFIED.
- Trust dimensions do not imply one another.
- ScopedApproval rejects a changed recipient, purpose, digest or action class.
- Expired/revoked approval blocks dispatch.
- Illegal trust and handoff transitions fail without state mutation.
- Handoff dispatch, receipt and processing states remain distinct.
- Quarantine records require evidence and preserve artifact digest references.
- Domain tests run without Spring context or database.

## 9. Acceptance criteria for implementation

The first implementation increment is acceptable only when:
1. All domain types compile on the declared Java 17 baseline.
2. No domain package imports Spring, JPA, HTTP or vendor SDK packages.
3. Unit tests cover all invariants and illegal transitions.
4. Static analysis and dependency checks pass.
5. API/serialization mapping tests prove that internal domain types are not accidentally exposed as public wire contracts.
6. Audit and state transition events are persisted through ports with failure behavior defined.
7. The original source artifact and digest remain recoverable according to approved retention policy.

This document is a design specification. It does not claim any of these implementation acceptance criteria have been executed.
