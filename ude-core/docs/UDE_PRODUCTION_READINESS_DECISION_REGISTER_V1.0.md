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

## Reconfirmed repository inventory (2026-12-20)

The Git tree at release candidate commit `775e6c51922c1f708d7680cbccf61030d0afd166` was enumerated recursively. The repository contains two Maven modules (`ude-core`, `ude-adapter-json`), 56 core production Java source files, four JSON-adapter production Java source files, 28 Java test source files, one exchange-envelope JSON schema, and one UDE CI workflow. No production database, transport, identity-provider, source-registry, key-custody or deployment module was found in this branch inventory.

The four JSON adapter classes are a codec, JSON Schema validator, payload digest helper and request fingerprint helper. They are not end-to-end production implementations of the core boundary ports. In particular, the JSON Schema validator accepts JSON text/trees and does not implement `SchemaValidationPort`'s `ExchangeEnvelope -> ValidationReport` contract; the digest helper consumes bytes supplied by its caller and does not retrieve payload references or implement `PayloadIntegrityVerificationPort`.

### Concrete port implementation gap

The following are required implementation work, not completed production adapters:

| Core boundary / capability | Repository finding | Missing deliverable |
|---|---|---|
| `ContractRegistry` | Interface only | Versioned contract registry adapter, governance/approval for contract publication |
| `SchemaValidationPort` | Interface only; JSON schema utility is not a port implementation | Adapter mapping schema/structural results to exchange-bound `ValidationReport` |
| `ProvenanceAssessmentPort` | Interface plus structural validator only | Authenticated source/collector registry, signed transformation evidence, historical revocation-aware verifier |
| `PayloadIntegrityVerificationPort` | Interface only; helper verifies caller-supplied bytes | Authenticated payload resolver, immutable object-version binding, allow-list/SSRF controls, canonicalizer, digest adapter |
| `CanonicalizationPort` | SPI only | Selected versioned canonicalization profile, reference implementation, cross-language golden test vectors |
| `AuthorizationPolicyPort` | Interface and local scope model only | Trusted issuer/identity/role validation, approval signature, revocation and dual-control adapter |
| `HandoffIdempotencyStore` | Interface and orchestration service only | Durable unique constraint, atomic claim/state transaction, concurrency/restart/uncertain-commit handling |
| `ExchangeAuditPort` | Append interface only | Append-only persistent event store, atomic sequence allocation, retention and access controls |
| `AuditCheckpointStore` | Interface only | Independent anti-rollback checkpoint storage and monotonic/latest-version anchor |
| `AuditCheckpointSignatureVerifier` | Interface only | Concrete algorithm, trusted-key lookup, key lifecycle/revocation and verifier implementation; matching signer is also absent |
| `HandoffGateway` | Interface only | Authenticated sender/receiver transport, dispatch controls, retry/status reconciliation and verifiable receipt adapter |
| `QuarantineRepository` | Interface only | Durable immutable versioned quarantine/custody store, retention/legal-hold and controlled release workflow |

### Cross-cutting missing implementation and verification

1. **Wiring and runtime:** no production composition root, dependency-injection configuration, application service, runtime configuration/secrets management, health/readiness endpoint, or operational executable was found in the UDE modules.
2. **Persistence:** no concrete database driver/schema/migration, transaction manager, durable outbox/inbox, backup/restore or disaster-recovery test was found.
3. **Security engineering:** no threat-model approval, SAST/SCA/secret/container scan workflow, SBOM, signed artifact/provenance pipeline, penetration test evidence or security finding disposition was found in the enumerated repository tree.
4. **Operational controls:** no production metrics/alerts, audit incident runbook, key-rotation/revocation runbook, retention/deletion/legal-hold procedure, incident response or recovery rehearsal evidence was found.
5. **Integration:** no verified PDS implementation repository/API contract, VVN01 integration adapter, V4.5.3 source archive, end-to-end cross-project test or approved data-classification mapping is present in this UDE branch.
6. **Release packaging:** no deployment/container/orchestration manifests, environment-specific configuration, release signing, rollback plan or deployed-environment health evidence was found.

The inventory proves these items are absent from this branch snapshot; it does not prove that no separate external system or document exists. External evidence must be supplied and reviewed before changing any item to complete.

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
