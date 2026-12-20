# PDS End-to-End Action Security Governance V1.0

**Scope:** Project Data Scanner (PDS), VVN01, UDE, and every independently governed system/engine registered under the PDS ecosystem.
**Status:** Approved-direction architecture requirement; implementation and runtime coverage remain unverified.
**Change boundary:** This document does not change Five Evidence, Three Lens, risk weights, confidence formula, routing thresholds, JudgeEngine authority, or any production policy.

## 1. Mandatory principle

Every system action, command, request, response, handoff, approval, configuration change, administrative operation, learning/simulation operation, and security event MUST be protected by the controls appropriate to its data classification and threat model.

"Encrypted" alone is not a sufficient security property. The baseline is:
1. authenticated identity;
2. explicit authorization and least privilege;
3. confidentiality protection in transit and at rest where applicable;
4. integrity and origin authentication;
5. replay/idempotency protection for state-changing operations;
6. attributable, tamper-evident audit;
7. key lifecycle and recovery governance;
8. human approval for designated high-impact operations.

A control failure, missing identity, unverifiable integrity, unavailable required key service, or ambiguous authorization MUST fail closed for protected/state-changing operations.

## 2. What must be protected

| Surface | Required protection |
|---|---|
| User/API and service-to-service traffic | TLS 1.2+ (prefer TLS 1.3); mutual TLS or equivalent workload identity for trusted internal service links |
| Commands, events, messages and handoffs | Authenticated origin, integrity protection, audience/scope binding, timestamp/expiry, unique ID, replay protection and idempotency |
| Databases, object storage, backups and snapshots | Encryption at rest; separately managed keys; access controls; backup encryption and restore verification |
| Secrets, credentials, API tokens and private keys | Dedicated secret/key management; never commit to source, logs, ordinary configuration or plaintext database fields |
| Audit and evidence metadata | Canonical serialization, digest/hash chaining, signed checkpoints and independently protected checkpoint storage |
| Sensitive fields in payloads | Field-level encryption or tokenization when storage/search/operational exposure requires it |
| Configuration, policy and model/rule changes | Signed/versioned change record, authenticated approver, separation of duties, review and rollback evidence |
| Build artifacts and dependencies | Verified provenance, integrity hashes/signatures, restricted publishing identity and dependency scanning |
| Logs, telemetry and simulation datasets | Data minimization, classification, access control, integrity protection and redaction of secrets/OTP/private data |

Do not encrypt public, non-sensitive metadata indiscriminately if it prevents required validation, search, safety inspection or audit. Apply data minimization and selective encryption based on classification.

## 3. Action envelope

Every state-changing or cross-system action should carry a verifiable security envelope, with fields selected for the operation:
- action/event ID and idempotency key;
- actor principal or workload identity;
- tenant, case, resource and audience scope;
- action type and requested operation;
- issued-at, expiry and replay-control value;
- authorization decision/policy version and approval reference when required;
- payload schema/version and canonical payload digest;
- integrity proof (authenticated transport and/or message signature);
- correlation/trace ID and resulting audit reference.

The receiver MUST validate identity, audience, scope, expiry, replay/idempotency, schema and integrity before executing. A user-supplied channel label or claimed identity is not trusted identity.

## 4. Cryptography and key governance

- Use established, maintained cryptographic libraries and standard protocols; do not design custom ciphers or signature algorithms.
- Use authenticated encryption (AEAD) for encrypted payloads and storage envelopes; use cryptographic hashes only for integrity linkage, not confidentiality.
- Use digital signatures where independent verification, provenance or approval attribution is required. A signature proves control of a key, not that the signer was authorized or that the content is true.
- Keep encryption keys, signing keys and data in separate trust boundaries. Signing keys must not be available to ordinary application processes beyond the minimum signing interface.
- Maintain key IDs, purpose, owner, creation/activation, rotation, expiry, revocation, compromise response and destruction/retention records.
- Support key rotation and re-encryption without losing historical verification capability; preserve retired public verification material and checkpoint evidence according to approved retention rules.
- Never log plaintext secrets, private keys, access tokens, passwords, OTPs or decrypted sensitive payloads.
- Define recovery and availability controls before relying on a key service; loss of a required key must not silently downgrade to unsigned/plaintext operation.

## 5. Audit, traceability and non-repudiation limits

- Record who/what initiated an action, what resource/scope it affected, which policy/approval was applied, the outcome and the related evidence.
- Use append-only audit interfaces, canonical event representation, sequence/link integrity, signed checkpoints and an independently protected checkpoint/head.
- Separate audit administration from application administration. A hash chain stored only beside the events is insufficient against privileged rollback or deletion.
- Audit events should be encrypted at rest and access-logged, while preserving the ability to verify integrity.
- Do not claim absolute non-repudiation from logs or a signature alone; identity proofing, key custody, authorization and trusted time are also required.
- Define retention, legal hold, deletion exceptions and privacy access rules before implementation.

## 6. High-impact action controls

The following operations require stronger approval and separation of duties:
- production deployment, rollback and emergency shutdown;
- changes to judgment, evidence, risk, confidence or routing policies;
- permission/role/key changes and secret rotation;
- data export, bulk access, retention override or quarantine release;
- external dispatch, 165 submission, financial/legal or other irreversible actions;
- disabling security controls, Guardian, audit or monitoring.

No engine may self-approve its own privilege increase, policy change, audit deletion or security-control bypass. Emergency containment must preserve evidence and audit history and must have a controlled recovery path.

## 7. System-specific application

- **PDS:** governs security requirements, system inventory, evidence of coverage and exception register; it is not the final human authority.
- **VVN01:** protect case submissions, case access, engine outputs, routing decisions, audit events and administrative changes. Encryption does not repair missing tenant/owner authorization; resource-level authorization remains a separate P0 requirement.
- **UDE:** protect payloads, provenance, authorization decisions, audit/checkpoints, idempotency claims, quarantine custody and handoff receipts. Dispatch remains blocked when required verification is unavailable.
- **UKRD:** protect connector credentials, observations, source metadata, refresh jobs and change events; public reference data may remain readable, but write authority and provenance must be authenticated.
- **Guardian / Sentinel / CIDS / other independent systems:** retain independent identities, keys, audit access and least-privilege boundaries; one system must not be able to silently disable another's safeguards.

## 8. Acceptance gates

Before any system is marked protected/verified, demonstrate:
1. TLS configuration and certificate/identity validation, including expiry and rotation.
2. At-rest encryption for databases, object storage, backups and exported snapshots.
3. Key separation, restricted access, rotation, revocation, backup/recovery and compromise drills.
4. Message signature or authenticated channel validation, scope/audience checks, expiry and replay tests.
5. Authorization tests for cross-user, cross-tenant and cross-case access.
6. Audit tamper, deletion, rollback, fork and checkpoint substitution tests.
7. Secret scanning and proof that secrets/OTP/private payloads do not leak into logs or artifacts.
8. Failure-mode tests: unavailable KMS, invalid certificate, revoked key, clock skew, duplicate request, partial commit and network outage.
9. Independent review and exact commit/test/CI evidence.

A source declaration, dependency, configuration flag, unit mock or successful build is not proof that runtime encryption is enabled.

## 9. Current implementation status and non-actions

This is a governance requirement and design baseline only. Existing inventories already identify gaps in VVN01 tenant/resource authorization and UDE durable audit/checkpoint/key-verification adapters. Do not represent those gaps as fixed by this document.

No production certificates, keys, secrets, KMS/HSM, database, connector, account, network endpoint or service was created or connected. No production data was migrated. No deployment or original-branch merge was performed.

Required tracking statuses:
- Requirement: REQUESTED / APPROVED / NEEDS_DEFINITION
- Implementation: NOT_FOUND / INTERFACE_ONLY / PARTIAL / IMPLEMENTED
- Verification: NOT_TESTED / TESTED / VERIFIED / FAILED
- Deployment: NOT_DEPLOYED / STAGING / DEPLOYED / SUSPENDED / QUARANTINED
- Runtime: UNKNOWN / HEALTHY / DEGRADED / UNAVAILABLE
