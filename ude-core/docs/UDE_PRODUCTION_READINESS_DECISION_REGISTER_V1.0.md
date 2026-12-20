# UDE Production Readiness and Decision Register v1.0

## Scope

This register separates completed framework-neutral domain work from production adapter work that cannot be safely selected without deployment, trust and integration decisions. UDE remains isolated on `ude/core-domain-v1.0`; this register does not authorize merging into PDS or VVN01.

## Implemented in the isolated branch

- Java 17 framework-neutral domain model and boundary ports.
- Exchange envelope JSON codec with Draft 2020-12 schema validation and strict boundary parsing.
- SHA-256/SHA-384/SHA-512 digest recomputation for caller-supplied canonical bytes.
- Versioned canonicalization SPI with exact profile-ID matching.
- Read-only preflight checks for contract, time window, schema, provenance and authorization.
- Explicit authorization-reference binding before policy evaluation.
- Provenance metadata structural assessment, explicitly not source authenticity.
- Deterministic SHA-256 audit-chain calculation and verification.
- Signed checkpoint model and verifier orchestration ports.
- Idempotency claim/fingerprint models and atomic durable-store port contract.
- Java 17 GitHub Actions CI for core and JSON adapter.

## Production adapter contract pack

- `UDE_PRODUCTION_ADAPTER_IMPLEMENTATION_CONTRACTS_V1.0.md` defines mandatory adapter behavior, fail-closed semantics, threat cases, and release gates for payload retrieval/integrity, durable idempotency, audit/checkpoint signing, provenance/source trust, authorization/revocation, and transport/receipt handling.
- This is a design contract only. It selects no vendor, database, identity provider, signature algorithm, canonicalization standard, or transport protocol, and does not claim any adapter is implemented.

## Production blockers requiring architecture decisions

| Area | Required decision or external dependency | Safe current state |
|---|---|---|
| Canonicalization and payload integrity | Select exact canonicalization standard/profile and compatibility policy; implement payload retrieval, canonicalization and digest-verification adapter | SPI and verifier orchestration exist; no production payload resolver/canonicalizer adapter |
| Provenance | Trusted source registry, evidence storage, collector identity and signature/timestamp trust | Structural validation only; no authenticity claims |
| Authorization | Identity provider, approval issuer, revocation source, policy owner and trusted approval evidence | Policy port and scoped approval model only |
| Idempotency | Production database/transaction manager, retention policy and delivery semantics | Atomic store contract only; no durable adapter |
| Audit | Append-only storage, independent checkpoint location, signature algorithm, key custody/rotation and trusted time | Hash chain and verifier ports only |
| Transport | Authenticated transport, sender/receiver identity binding, retry and receipt semantics | Gateway interface only; no dispatch |
| Integration | Approved PDS/VVN01 API/schema inventory, V4.5.3 source archive and compatibility review | No production integration or merge |

## Required production acceptance gates

1. A concrete adapter exists for every required port and has isolated integration tests.
2. Core and adapters pass Java 17 CI on the exact release commit.
3. Dependency, secret, static and container security scans are reviewed; findings are dispositioned.
4. Concurrency, restart/replay, timeout, partial-failure and recovery tests pass.
5. Audit chain and independently protected checkpoints survive rollback/tamper simulations.
6. Authorization revocation and scope mismatch tests fail closed.
7. Cross-system contract compatibility and data classification are reviewed.
8. Rollback plan, data retention, operational alerts and incident handling are documented.
9. Human governance approval is recorded before any production integration or deployment.

## Release-state vocabulary

- **Implemented**: source code exists.
- **CI passed**: exact commit passed the configured workflow.
- **Adapter integrated**: concrete external implementation exists and is tested.
- **Security reviewed**: threat model and findings reviewed.
- **Integrated**: approved cross-system integration completed.
- **Deployed**: release is running in the target environment and health is verified.

No earlier state implies a later one. A CI pass does not establish production readiness or deployment.
