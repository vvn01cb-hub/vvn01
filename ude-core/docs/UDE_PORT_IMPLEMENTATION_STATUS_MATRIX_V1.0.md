# UDE Port Implementation Status Matrix v1.0

**Baseline:** `ude/core-domain-v1.0` at `6afc0c2d6ab2b7e00f5e93c70ff28e3fc618febe`  
**Purpose:** Separate domain contracts and test doubles from production-capable adapters.  
**Status:** Source inventory only; no production deployment or external-system readiness is implied.

## Status definitions

- **INTERFACE_ONLY** — Port exists; no concrete production adapter was found in the inspected branch.
- **PARTIAL** — A concrete component exists, but it does not provide the production guarantees required by the port contract.
- **LOCAL_IMPLEMENTATION** — A concrete in-process implementation exists; durable, distributed, or externally governed guarantees remain unproven.
- **PRODUCTION_UNVERIFIED** — Implementation evidence exists, but required operational and adversarial acceptance has not been demonstrated.

## Port inventory

| Port | Current source evidence | Status | Remaining acceptance |
|---|---|---|---|
| AuthorizationPolicyPort | DenyAllAuthorizationPolicyAdapter | PARTIAL | Trusted issuer/approver identity, scoped policy, revocation, dual control, outage behavior |
| ContractRegistry | ImmutableContractRegistry | LOCAL_IMPLEMENTATION | Trusted registry source, publication governance, persistence, version distribution and rollback |
| CanonicalizationPort | RFC 8785 JSON canonicalization adapter | PARTIAL | Full RFC 8785 vectors, cross-implementation differential tests, fuzz/property tests |
| PayloadBytesResolverPort | Port only | INTERFACE_ONLY | Secure object resolution, tenant binding, version pinning, size/time limits, SSRF and redirect defenses |
| PayloadIntegrityVerificationPort | Digest and resolved-payload verification components | PARTIAL | Trusted byte resolver integration, mutation/substitution, algorithm/profile mismatch and repeatability tests |
| ProvenanceAssessmentPort | StructuralProvenanceAssessmentAdapter | PARTIAL | Trusted source identity, collector attestation, signature and transformation-chain verification |
| ProvenanceMetadataResolverPort | Port only | INTERFACE_ONLY | Trusted metadata resolution, historical trust lookup, revocation and registry-outage behavior |
| SchemaValidationPort | JSON Schema validation adapter | PARTIAL | Semantic/cross-field validation and schema-version compatibility acceptance |
| ExchangeAuditPort | Port only | INTERFACE_ONLY | Durable append-only persistence, transaction boundary, tenant isolation and tamper tests |
| AuditCheckpointStore | Port only | INTERFACE_ONLY | Independently protected durable checkpoint/head, rollback and deletion detection |
| AuditCheckpointSignatureVerifier | Verification Port and signing payload model | INTERFACE_ONLY | Concrete cryptographic verifier, trusted key lifecycle, rotation/revocation and key-custody tests |
| HandoffGateway | Port only | INTERFACE_ONLY | Authenticated transport, receipt validation, duplicate delivery, uncertain outcomes and reconciliation |
| HandoffIdempotencyStore | Port only; orchestration service exists | INTERFACE_ONLY | Durable unique claims, atomicity, concurrent claims, restart/failover and retention-boundary tests |
| QuarantineRepository | Port only | INTERFACE_ONLY | Durable isolated storage, custody log, retention/legal hold, access control and recovery tests |

## Non-negotiable safety boundaries

1. A Port interface is not a production adapter.
2. A structural provenance result is not proof that a source is authentic.
3. A successful preflight is not dispatch authorization and does not mean a handoff occurred.
4. Hash-chain verification of a supplied segment does not by itself detect deletion of the tail or rollback of the entire chain; an independently protected checkpoint is required.
5. A signature-verifier interface or signing payload is not a key vault, HSM integration, or proof of key custody.
6. Test doubles and in-memory implementations must not be counted as durable persistence, distributed concurrency, or disaster-recovery acceptance.

## Required next steps

1. Implement and test adapters independently, beginning with storage and identity boundaries.
2. Keep each adapter fail-closed when trust, authorization, integrity, or key services are unavailable.
3. Add database integration tests and concurrency/restart/failover tests only after the persistence technology and deployment topology are selected.
4. Keep VVN01 and UDE databases, credentials, test fixtures, and CI environments separate.
5. Record the exact commit SHA, test command, runtime version, test report, and unresolved blockers for every acceptance result.
