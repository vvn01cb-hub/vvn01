# UDE Core Domain (Java 17)

This is an isolated UDE implementation branch. It is not merged into PDS or VVN01.

## Implemented domain foundation

- Java 17, framework-neutral Maven module.
- Exchange identity, semantic contract version and immutable exchange envelope.
- Payload digest metadata with defensive copying.
- Validation issue/report models and validation consistency invariants.
- Provenance source and transformation records, immutable metadata, evidence-based reports, and a structural-only metadata validator (no authenticity claims).
- Independent trust dimensions and evidence-bearing trust transition policy; reason-code prefixes are classification markers only and never authenticate a human or grant authorization.
- Exact-scope, time-bounded and revocable human approval model.
- Handoff lifecycle and receipt models separating dispatch, receipt and processing.
- Quarantine record, custody event, immutable transition and fail-closed lifecycle policy.
- Framework-neutral ports for contract registry, schema validation, canonicalization, provenance assessment, authorization policy, handoff, quarantine persistence and append-only audit.
- Read-only `ExchangePreflightService` that checks contract support, envelope time window, schema outcome, provenance, actual payload digest verification and authorization.
- Core-enforced approval binding to the exact exchange purpose, payload digest and recipient, before the authorization-policy adapter is called.
- Preflight cannot report READY unless a configured `PayloadIntegrityVerificationPort` confirms byte-level digest recomputation; the compatibility constructor deliberately denies readiness.
- Authorization policy evaluation is gated behind successful contract, time-window, schema, provenance and payload-integrity checks; failed technical prerequisites prevent the policy adapter from being called.
- Preflight explicitly binds the supplied approval ID to the envelope's `authorizationRef` before invoking the authorization-policy port.
- `AuditChainIntegrityService` calculates and verifies deterministic SHA-256 audit-chain entries using versioned, length-prefixed UTF-8 encoding.
- `AuditChainCheckpointVerifier` checks a complete chain against an independently stored latest signed checkpoint through explicit storage and signature-verification ports.
- `AuditCheckpointSigningPayload` defines deterministic, versioned signature input for checkpoint sequence, head hash, key ID and signing timestamp.
- Idempotency claim models and `HandoffIdempotencyStore` port define atomic first-acceptance, duplicate reuse and changed-fingerprint conflict outcomes.
- `HandoffIdempotencyService` delegates claim decisions to the durable store port and fails closed when no decision is returned.
- `ExchangePreflightResult` reports blockers and is ready only when every required check passes.

## Preflight and audit safety boundaries

The preflight service does not dispatch data, persist records, create approvals or execute external actions. Unsupported contracts, envelopes outside their validity window, missing/mismatched reports, incomplete provenance, missing approvals, approval-reference or envelope-scope mismatches, missing payload digest verification and failed checks block readiness. A READY result only means the exchange may proceed to a separately implemented and authorized handoff step; it does not mean data was sent or accepted.

The audit-chain service verifies the complete supplied segment from sequence 1 and a genesis hash. The checkpoint verifier can compare its head with a latest signed checkpoint obtained through ports, but no concrete protected checkpoint store, signer, key management or signature algorithm is implemented. Anti-rollback depends on those independent production controls. No append-only storage or distributed sequence allocation is implemented.

Provenance verification boundaries are defined in `docs/PROVENANCE_VERIFICATION_CONTRACT_V1.0.md`; structural completeness is not source authenticity. Trust-state boundaries are defined in `docs/TRUST_STATE_BOUNDARY_CONTRACT_V1.0.md`. Approval binding and policy-adapter duties are defined in `docs/AUTHORIZATION_SCOPE_CONTRACT_V1.0.md`. Production blockers and release acceptance gates are tracked in `docs/UDE_PRODUCTION_READINESS_DECISION_REGISTER_V1.0.md`.

## Port boundary

Interfaces in `com.vvn01.ude.port` are adapter contracts only. They do not provide persistence, network transport, authorization-provider or audit-storage implementations. `CanonicalizationPort` requires a concrete adapter to expose an exact versioned profile ID and deterministic canonicalization; no production payload canonicalizer is bundled in the core. The handoff gateway is not invoked by preflight.

## Explicit non-goals

- No Spring Boot runtime, persistence adapter, transport adapter, digital-signature verification or network dispatch implementation.
- A digest records content identity metadata; it does not prove origin or factual truth.
- Trust labels do not independently authorize handoff.
- Transition policies validate proposed state changes; they do not persist events or execute actions.
- This module is not integrated with PDS or VVN01.

## Build and test

Run from this directory with Java 17+ and Maven:

```sh
mvn -q test
```

GitHub Actions Java 17 Maven CI is configured for the isolated UDE branch. CI status must always be checked against the exact branch-head commit; an earlier successful run does not verify later commits.

## Status

Implemented in the isolated branch: domain models, quarantine and trust transition policies, adapter ports, read-only preflight service, approval-reference binding, canonicalization SPI, deterministic audit-chain calculation/verification and signed-checkpoint verification orchestration. The latest branch-head commit and its own CI result must be checked before describing the current state as passing.

Still pending: production canonicalization-profile implementation, concrete provenance and authorization adapters, a concrete durable idempotency store with database uniqueness and transactional inbox/outbox, receipt persistence, append-only audit storage, concrete independently protected checkpoint storage/signing/key management, dependency/static analysis, security review and integration design approval.
