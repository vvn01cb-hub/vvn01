# Three-Project Integration Inventory & Planning V1.0

- Status: PHASE 1 — INVENTORY / PLANNING ONLY
- Date: 2026-12-20
- Governance: TCGC baseline; no source-code mutation authorized in this phase.
- Scope: Project Data Scanner (PDS), VVN01 Core, Unified Data Exchange (UDE).
- Important: This document records observed repository state separately from prior design/context claims. It does not certify source completeness, compilation, tests, or deployment.

## 1. Executive Summary

The target architecture is a modular platform with three independently versioned projects:

1. PDS — platform-level scanning, parsing, discovery, orchestration, and capability coordination.
2. VVN01 — independent specialist anti-fraud analysis and case workflow.
3. UDE — independent data contract, validation, provenance, and secure exchange layer.

Recommended integration pattern: modular composition through versioned contracts and adapters. Do not merge source repositories, databases, release histories, or specialist decision authority by default.

Current source evidence is incomplete. The only GitHub repository visible to the connected account in this inspection is `vvn01cb-hub/vvn01`. Its `main` branch tree contains README.md and three architecture documents; it does not contain Java source, build files, test source, or a separately identifiable UDE codebase. No source-code integration can responsibly begin until the missing source packages or repository locations are supplied and verified.

## 2. Inspection Method and Evidence Boundary

Inspected:
- Accessible GitHub repository list for the connected account.
- Recursive tree of `vvn01cb-hub/vvn01` at `main`.
- Existing architecture documents already present in that tree.

Repository:
- URL: https://github.com/vvn01cb-hub/vvn01
- Branch inspected: `main`
- Tree commit: `c46c80d67b07bcc4fe54eafd6c0f49a58a75488a`
- Recursive tree response: `truncated=false`
- Files observed: 4 (README.md plus 3 Markdown architecture documents).
- Directories observed: docs/, docs/architecture/.

Observed files:
- `README.md`
- `docs/architecture/PDS_UNIVERSAL_ENGINE_MASTER_REGISTRY_V1.0.md`
- `docs/architecture/NIRA_ENGINE_CONTRACTS_V1.0.md`
- `docs/architecture/NIRA_JAVA_IMPLEMENTATION_BLUEPRINT_V1.0.md`

No original source files were changed. No branches were merged. No build or test commands were run.

## 3. Per-Project Inventory

### 3.1 Project Data Scanner (PDS)

| Inventory item | Current finding | Status |
|---|---|---|
| Product role | Universal-plus scanning and coordination platform | DESIGN KNOWN |
| Integration style | Modular; data sources both structured and unstructured | DESIGN KNOWN |
| Engine registry | Master registry document present | DOCUMENT VERIFIED |
| NIRA contracts | Contract document present | DOCUMENT VERIFIED |
| Java implementation blueprint | Java 17+/Spring Boot blueprint present | DOCUMENT VERIFIED |
| Java source code | Not present in inspected repository tree | NOT FOUND IN INSPECTED TREE |
| Build files (Gradle/Maven) | Not present in inspected repository tree | NOT FOUND IN INSPECTED TREE |
| Tests | Not present in inspected repository tree | NOT FOUND IN INSPECTED TREE |
| Database/schema/migrations | Not present in inspected repository tree | UNKNOWN |
| Runtime/deployment | Not verified | UNKNOWN |

PDS repository evidence is documentation-only at this inspected revision. Architecture documents are not executable implementation.

### 3.2 VVN01 Core

| Inventory item | Current finding | Status |
|---|---|---|
| Specialist role | Anti-fraud evidence analysis and case workflow | DESIGN KNOWN |
| Core flow | ScamInputController → InputCenter → specialist engines → JudgeEngine → ResultGenerator → CaseRepository | DESIGN KNOWN |
| Core engines | FiveEvidence, ThreeLens, Scam DNA, Risk, Routing | DESIGN KNOWN |
| Routing modes | AUTO / HUMAN_REVIEW / HUMAN_FIRST | DESIGN KNOWN |
| Source repository | No separate VVN01 source repository visible in the connected GitHub repository list | SOURCE LOCATION REQUIRED |
| V4.5.3 ZIP | User previously reported downloading it; file bytes are not currently available for inspection | NOT YET INSPECTED |
| Build files / dependencies | Not verified against current V4.5.3 source | UNKNOWN |
| Tests | Historical V4.5 test reports exist in prior project context; not freshly rerun against V4.5.3 | HISTORICAL ONLY |
| Database/schema/migrations | Not verified | UNKNOWN |

Historical reports about V4.5 must not be treated as fresh V4.5.3 verification. Required next evidence: original VVN01 repository URL or source ZIP, exact version, and checksum.

### 3.3 Unified Data Exchange (UDE)

| Inventory item | Current finding | Status |
|---|---|---|
| Specialist role | Canonical contracts, schema/provenance validation, trust state, secure handoff, audit | DESIGN KNOWN |
| Core modules | CanonicalContract, SchemaValidator, ProvenanceValidator, TrustStateManager, DomainMapper, CompatibilityChecker, HandoffManager, ExchangeAuditLogger | DESIGN KNOWN |
| Trust states | UNKNOWN, SOURCE_VERIFIED, CONTENT_VALIDATED, HUMAN_APPROVED, DISPUTED, REJECTED | DESIGN KNOWN |
| Source repository | No separate UDE repository visible in the connected GitHub repository list | SOURCE LOCATION REQUIRED |
| Java/source files | Not available in inspected repository tree | NOT VERIFIED |
| Build/dependencies/tests | Not verified | UNKNOWN |
| Database/schema/migrations | Not verified | UNKNOWN |
| Security implementation | Contract/security design is known; implementation is unverified | DESIGN ONLY |

UDE must remain an independent validation and exchange boundary. A source-verified state must never be interpreted as proof that the content itself is true.

## 4. Initial Integration Difference Matrix

| Dimension | PDS | VVN01 | UDE | Integration decision |
|---|---|---|---|---|
| Primary responsibility | Universal scan/orchestration | Anti-fraud specialist analysis | Data contract/exchange validation | Keep separate |
| Owns specialist conclusions | No | Yes, within its defined workflow | No | No cross-project override |
| Data input | Files, structured/unstructured sources, authorized adapters | Case inputs and evidence | Canonical exchange envelope | UDE validates handoff |
| Output | Parsed/normalized scan findings and task coordination | Evidence analysis, risk, routing, case result | Validated exchange result and audit trail | Versioned contracts |
| Authority | Platform coordination only | Specialist decision scope | Validation/handoff scope | Separate least-privilege policies |
| Persistence | Platform metadata/indexes (to be verified) | CaseRepository (to be verified) | Exchange/audit records (to be verified) | No shared writable database by default |
| Release/version | Independent | Independent | Independent | Independent release trains |
| Failure isolation | Platform service boundary | Specialist service boundary | Exchange boundary | Circuit breakers and quarantine |

## 5. Proposed Modular Dependency Diagram

```text
                    TCGC GOVERNANCE BASELINE
              (ethics, identity, audit, authority)
                              |
                              v
                  PDS PLATFORM / NIRA COORDINATOR
                    |                    |
            scan/parse/intent       task orchestration
                    |                    |
                    +---------+----------+
                              |
                       UDE CONTRACT GATE
             schema / provenance / purpose / policy
                              |
                    signed, versioned handoff
                              |
                              v
                    VVN01 SPECIALIST CORE
          FiveEvidence / ThreeLens / ScamDNA / Risk
                     / Routing / Judge workflow
                              |
                       result handoff
                              |
                              v
                      UDE VALIDATION
                              |
                              v
                 PDS presentation / audit index

  Independent project databases, source repositories, release tags,
  build pipelines, and specialist authority boundaries remain separate.
```

This is a target design, not a statement that these connections currently exist.

## 6. Contract and Boundary Rules

1. Every cross-project request must carry a contract identifier and semantic version.
2. Every handoff must include request ID, correlation ID, producer identity, consumer identity, timestamp, purpose, data classification, provenance references, schema version, payload hash, expiry, and authorization context.
3. Authentication, authorization, integrity validation, provenance validation, and content assessment are separate checks.
4. PDS may identify and route a request; it cannot replace VVN01's specialist conclusion.
5. UDE may reject, quarantine, or mark an exchange inconclusive; it cannot manufacture a specialist verdict.
6. VVN01 may return specialist analysis; it cannot alter PDS platform governance or UDE validation rules.
7. A successful data handoff does not mean that the data is factually true or that a downstream action is authorized.
8. No shared writable database tables by default. Prefer explicit APIs/events and independently owned storage.
9. High-impact, irreversible, external, or legally consequential actions require the designated human authorization path.
10. NIRA matching is not authorization; authorization is not execution; execution is not verified completion.

## 7. Conflict and Risk Register

| ID | Risk | Current status | Required mitigation |
|---|---|---|---|
| R-01 | Missing VVN01 source package/repository | OPEN — BLOCKER | Obtain exact source and checksum |
| R-02 | Missing UDE source package/repository | OPEN — BLOCKER | Obtain exact source and checksum |
| R-03 | PDS executable implementation absent from inspected tree | OPEN — BLOCKER | Locate source or establish approved baseline |
| R-04 | Historical V4.5 test claims could be confused with V4.5.3 | OPEN | Re-run tests on exact received source |
| R-05 | Java/Spring/dependency version mismatch | UNKNOWN | Inspect build files and dependency locks |
| R-06 | Duplicate or conflicting DTO/schema definitions | UNKNOWN | Compare models and define canonical contracts |
| R-07 | Database ownership/schema collisions | UNKNOWN | Inventory migrations and data owners |
| R-08 | Cross-project privilege escalation | DESIGN RISK | Separate service identities and policy checks |
| R-09 | Provenance or trust-state overclaim | DESIGN RISK | Preserve source/content trust distinctions |
| R-10 | Integration changes break existing specialist behavior | DESIGN RISK | Baseline tests, adapters, rollback, regression suite |
| R-11 | Secret/license/third-party dependency exposure | UNKNOWN | Secret scan, SBOM, license review before integration |
| R-12 | Audit trail gaps or replayed handoffs | DESIGN RISK | Signed envelopes, nonce/idempotency, expiry, append-only audit |

## 8. Required Source Intake Manifest

For each project, collect:
- Canonical repository URL and owner.
- Exact branch/tag/commit and release version.
- Original ZIP/archive or repository snapshot.
- SHA-256 checksum of each archive.
- Complete source tree including hidden build/config files.
- Gradle/Maven wrapper and build files; dependency lockfiles.
- Test sources, fixtures, test reports, and CI configuration.
- Database schemas, migrations, seed data (sanitized).
- API/OpenAPI/AsyncAPI/JSON Schema definitions.
- Runtime/deployment manifests and environment variable names (never secret values).
- SBOM and license notices, where available.
- Known issues, unsupported features, and prior release notes.

Do not upload production secrets, private keys, passwords, or real sensitive case data. Use sanitized fixtures.

## 9. Safe Integration Plan

### Phase 1A — Source intake and baseline (blocked pending source packages)
- Freeze and hash originals.
- Record version, commit, file inventory, dependencies, licenses, APIs, schemas, tests, and runtime configuration.
- Build each project independently without edits.
- Run its existing tests and record the baseline.
- If a project cannot build, preserve the exact failure logs and do not silently repair the baseline.

### Phase 1B — Architecture and contract comparison
- Compare package namespaces, module boundaries, dependency graphs, data models, API semantics, auth models, and persistence ownership.
- Identify duplicate concepts, incompatible types, cyclic dependencies, and privilege overlaps.
- Produce a field-level contract mapping and compatibility matrix.

### Phase 1C — Integration design approval
- Define versioned UDE contracts and adapters.
- Define service identities and least-privilege access.
- Define failure isolation, retry/idempotency, quarantine, audit, and rollback.
- Review the plan against TCGC and department non-interference rules.
- Do not modify core source until the baseline and integration design are approved.

### Phase 2 — Implementation (not authorized by this phase)
- Implement adapters in isolated branches/modules.
- Keep original projects independently buildable and releasable.
- Run contract, integration, security, and regression tests.
- Promote only through reviewed pull requests and signed release artifacts.

## 10. Rollback and Preservation Strategy

- Never overwrite original archives or tags.
- Keep immutable source snapshots and SHA-256 manifests.
- Use dedicated integration branches; never develop directly on protected release branches.
- Keep each project independently buildable.
- Store integration changes as adapter modules or narrowly scoped commits.
- Record every schema/contract migration and provide a tested reverse migration where safe.
- On failure: stop promotion, quarantine the failing artifact, preserve logs and hashes, restore the last known-good release, and require review before retry.
- Do not delete evidence or rewrite historical audit records during rollback.

## 11. Phase 1 Exit Criteria

Phase 1 is complete only when all are true:
- [ ] Canonical source locations for all three projects are confirmed.
- [ ] Exact version/commit and SHA-256 are recorded for each source package.
- [ ] File, build, dependency, API, schema, test, database, and deployment inventories exist for all three.
- [ ] Independent baseline build/test results are recorded, including failures.
- [ ] Cross-project difference matrix and dependency graph are based on actual source evidence.
- [ ] Conflicts and risks have owners and mitigation decisions.
- [ ] UDE contract mapping and authority boundaries are reviewed.
- [ ] Rollback and evidence-preservation procedure is documented.
- [ ] Human project owner approves moving to Phase 2.

## 12. Current Phase 1 Status

- PDS repository/documentation inspection: COMPLETE for the currently accessible repository tree.
- VVN01 design inventory: PARTIAL; implementation source not yet inspected.
- UDE design inventory: PARTIAL; implementation source not yet inspected.
- Three-project source-level comparison: BLOCKED pending VVN01 and UDE sources and PDS implementation source.
- Dependency graph from actual source: NOT STARTED.
- Independent baseline builds/tests: NOT RUN.
- Core code modifications: NONE.
- Integration/merge/deployment: NOT STARTED.

**Next required input:** provide the VVN01 V4.5.3 ZIP (or its canonical GitHub repository URL) and the UDE source package/repository URL. Also identify the PDS implementation source if it is stored outside the currently accessible repository. Once source is available, perform read-only inventory and checksums before any code change.
