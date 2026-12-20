# PDS Remediation Task System (PRTS) V1.0

- System ID: PDS-PRTS-001
- Canonical name: PDS 缺失補正代辦與驗收追蹤系統
- Owner: Project Data Scanner governance / quality domain
- Task backend: GitHub Issues in `vvn01cb-hub/vvn01`
- Status: OPERATIONAL ISSUE QUEUE / IN-APP UI NOT IMPLEMENTED
- Scope: PDS, VVN01, UDE and registered independent systems
- Safety boundary: remediation branches, synthetic test data and authorized non-production environments only

## 1. Purpose and separation of duties

PRTS is the persistent work queue for source-backed defects, missing implementations, incomplete tests, failed acceptance, blocked dependencies and documentation drift.

PRTS is separate from ESIVS:
- **ESIVS** executes isolated, linked, system, stress, security and operational tests and produces evidence.
- **PRTS** receives gaps from ESIVS or source audits, assigns priority and dependencies, tracks approved repair, requests independent retest and records closure.
- The component being repaired cannot certify itself.
- PDS coordinates the registry and acceptance record; specialist system owners remain responsible for their own code and domain decisions.

A GitHub issue is a real persistent work item. This repository currently has no dedicated in-app remediation dashboard; no empty UI or placeholder is represented as implemented.

## 2. Work item identity and required fields

Each task must have a stable ID in the form `PDS-GAP-YYYY-NNNN` and record:
- systemId, engineId, component type and owner domain;
- source repository, path, branch, exact source commit and version;
- requirement state, implementation state, verification state, deployment state and runtime state independently;
- severity/priority, impact, dependencies, blocker and approval requirement;
- reproducible observation, synthetic fixture ID, expected/actual behavior;
- acceptance criteria and exact test command/suite;
- remediation commit, retest commit, CI run URL, sanitized log/artifact reference;
- implementer, independent reviewer, approval reference and closure reason.

Do not include raw PII, credentials, OTP, private keys, unmasked conversation or production records in issues or test artifacts.

## 3. Lifecycle

`DETECTED → TRIAGED → APPROVAL_PENDING → APPROVED → IN_PROGRESS → FIXED_PENDING_RETEST → VERIFIED → CLOSED`

Additional states:
- `BLOCKED`: missing source, contract, environment, permission or policy approval.
- `REJECTED`: invalid or out-of-scope request with reason and reviewer.
- `REOPENED`: regression or insufficient evidence after closure.

GitHub issue open/closed state is the durable queue state. The lifecycle state, owner, blocker, evidence and next action must be kept in the issue body. Closing an issue is permitted only after the independent reviewer records the exact retest commit and successful CI/evidence.

## 4. Priority policy

- **P0**: decision integrity, identity/tenant authorization, data exposure, security boundary, evidence integrity or high-impact fail-open defect.
- **P1**: engine correctness, missing direct tests, broken inter-engine contract, major reliability or operational gap.
- **P2**: documentation, usability, non-critical automation or deferred optimization.
- **P3**: low-impact improvement with no current acceptance blocker.

Priority does not grant authority to change core policy. V-24/V-26 and Five Evidence / Three Lens / Confidence / Risk / Routing / Judge behavior require explicit human policy approval before behavior changes.

## 5. Closure gate — no fake completion

A task cannot be marked VERIFIED/CLOSED merely because:
- a Java class, Spring bean, interface, route, page or button exists;
- a method returns a non-null object;
- code compiles or a Docker image builds;
- a mock/stub passes;
- a pipeline indirectly calls the engine;
- a different commit passed CI;
- a specification or manual exists.

Minimum evidence:
1. Source path and exact branch/commit.
2. Direct executable behavior test for the declared capability.
3. Negative/boundary/error test appropriate to its contract.
4. Linked contract tests for upstream/downstream dependencies.
5. Regression evidence and exact commit CI result.
6. Independent review by someone other than the implementer.
7. Deployment/runtime evidence only if deployment or runtime acceptance is claimed.

If the frontend is not present, UI acceptance is BLOCKED / NOT FOUND, not passed. If an external sandbox or credential is unavailable, that test remains BLOCKED.

## 6. Initial live backlog

The following issues were created as the first live queue. All remain OPEN until their individual acceptance gates are satisfied.

| Gap ID | Priority | Work item | GitHub issue |
|---|---|---|---|
| PDS-GAP-2026-0001 | P1 | PRTS lifecycle and independent closure governance | [#3](https://github.com/vvn01cb-hub/vvn01/issues/3) |
| PDS-GAP-2026-0002 | P1 | VVN01 per-engine direct behavior and contract coverage | [#4](https://github.com/vvn01cb-hub/vvn01/issues/4) |
| PDS-GAP-2026-0003 | P0 | V-24 / V-26 decision integrity policy approval and regression | [#5](https://github.com/vvn01cb-hub/vvn01/issues/5) |
| PDS-GAP-2026-0004 | P1 | ESIVS load, soak, concurrency and fault-injection tests | [#6](https://github.com/vvn01cb-hub/vvn01/issues/6) |
| PDS-GAP-2026-0005 | P1 | VVN01 frontend/UI real-operation acceptance | [#7](https://github.com/vvn01cb-hub/vvn01/issues/7) |
| PDS-GAP-2026-0006 | P0 | VVN01 identity, tenant and case-level authorization | [#8](https://github.com/vvn01cb-hub/vvn01/issues/8) |
| PDS-GAP-2026-0007 | P1 | PDS / NIRA / UKRD / independent-system source and implementation inventory | [#9](https://github.com/vvn01cb-hub/vvn01/issues/9) |

The issue tracker is the live queue; this table is its versioned index. When issue state changes, update this register in the same remediation change.

## 7. Relationship with ESIVS

ESIVS feeds PRTS with:
- missing source/implementation;
- bean-only or placeholder-only behavior;
- direct-test gaps;
- linked contract failures;
- stress, soak, security and fault-injection failures;
- skipped or blocked acceptance cases;
- UI operation paths that do not reach a real capability.

PRTS feeds ESIVS with:
- approved acceptance criteria;
- target commit and test fixture identifiers;
- remediation candidate requiring retest;
- regression targets and dependency chain.

No automatic policy modification is permitted. ESIVS may block release; PRTS may coordinate repair; neither can grant permissions or self-approve consequential changes.

## 8. Current implementation boundary

Implemented now:
- durable GitHub Issues queue with seven initial work items;
- stable gap IDs and issue-to-register mapping;
- documented lifecycle, required evidence and independent closure gates.

Not implemented:
- dedicated in-app dashboard or REST task API;
- automatic conversion of CI failures into issues;
- automatic assignment, SLA timers, notifications or escalation;
- cross-repository synchronized project board.

These remain explicit future tasks and must not be presented as active features.


## 10. MVP Scope Lock — Article 15 / 16 constrained remediation

**Status:** ACTIVE SCOPE FREEZE — 2026-12-20

This remediation window is restricted to the existing VVN01 and UDE remediation branches:
- VVN01: `work/pds-vvn01-parallel-remediation-2026-12-20`
- UDE: `work/pds-ude-parallel-remediation-2026-12-20`

No new system, engine family, repository, service, database, external account, paid resource, production credential, certificate, KMS/HSM or production deployment is authorized by this scope lock. Do not expand other registered governance, security, learning or ecosystem systems; keep them recorded as NOT_FOUND / NOT_IN_SCOPE and do not implement them in this remediation window.

The governing Article 15 requirements are mandatory:
- Maintain separate requirement, implementation, verification, deployment and runtime states.
- A document, commit, build, unit test, mock or prior SHA is not proof of end-to-end enforcement.
- Every status claim must cite exact source path, branch, commit, test evidence and CI run; deployment/runtime claims additionally require environment evidence.
- Unresolved high-risk gaps remain blockers; never report them as protected or complete.

Article 16 mandatory implementation priorities are mapped into the existing VVN01/UDE work only. This scope lock does not authorize new infrastructure or production release.

## 11. MVP work breakdown — executable work vs human approval

### 11.1 VVN01 P0 — decision integrity (V-24 / V-26 / Routing)

**User-approved acceptance expectations for this MVP:**
1. Text claims such as “official website”, “official app” or “official announcement” cannot clear source Unknown or create a risk reduction.
2. Unverified, observed-only, user-supplied or non-independent evidence cannot contribute to Confidence.
3. LOW-risk cases cannot route to AUTO when confidence is below the existing threshold, evidence coverage is incomplete, independent counter-evidence is insufficient, or decision context is absent.
4. Quoted, negated, hypothetical and third-party claims remain unverified without trusted verifier evidence.

**Current source observation at VVN01 `78c29cb139d64f06001957f44e454d3fd622acd6`:**
- `UnknownEngine` always retains “真實官方來源尚未確認”; a phrase in user text is not source authentication.
- `CounterEvidenceEngine` marks all text-derived findings as insufficient independent counter-evidence; RiskEngine therefore does not apply the -8 counter-evidence reduction from text-only claims.
- `ConfidenceEngine` accepts only VERIFIED + independentlyVerified items from OFFICIAL or INDEPENDENT source types.
- `RoutingEngine` retains the current 70 confidence threshold, requires 100 evidence coverage and sufficient independent counter-evidence for LOW-risk AUTO; the compatibility entry point without context fails closed.
- V-24 has 4 active tests; V-26 has 7 active tests; Routing has direct boundary tests.

**Verification state:** At `78c29cb139d64f06001957f44e454d3fd622acd6`, Maven ran 96 tests with 1 failure in ESIVS catalog assertion; V-24/V-26/Routing suites themselves passed. Failure cause: catalog gate expected 3 and 1 disabled tests although both suites are now active. Test-only correction committed as `ccb4f03030017aade65fbdd1f0aed951bfbed310`; exact-commit CI run 50620201271 was queued when this register was updated. Do not report it passed until the run completes.

**Frozen policy boundary:** Keep the current numeric AUTO threshold at 70 for this MVP. No threshold, weight, Five Evidence, Three Lens, Risk, Routing or Judge semantic change without separate explicit approval.

### 11.2 VVN01 P0 — tenant and resource authorization

**Executable work:**
- Add synthetic-principal negative tests for cross-user, cross-tenant, cross-case and insufficient-role reads/writes.
- Cover case, event, audit, attachment, export and terminal ingress paths.
- Deny by default and avoid revealing whether another tenant's case exists.
- Propagate one trusted authorization context across API and terminal entry points.

**Human approval blockers:**
- Trusted identity issuer and immutable subject claim.
- Tenant membership and multi-tenant user semantics.
- Role matrix and service-account permissions.
- Legacy case/event ownership reconciliation.
- Retention, legal hold, export, delegation and ownership-transfer policy.

No ownership may be inferred from caseId, IP, channel or request body. Do not perform production identity-provider connection, production migration, owner backfill or deployment.

### 11.3 VVN01 P1 — concurrent request idempotency

**Executable work:**
- Real JDBC integration tests for concurrent first requests, identical retries, conflicting payload reuse, timeout/unknown outcome, transaction rollback and restart.
- Guarantee one canonical durable result and prevent duplicate/overwritten event and audit side effects.
- Use deterministic concurrency coordination rather than timing-only tests.

**Human decision blocker:** Confirm idempotency key tuple, retention and conflict semantics before schema is fixed. Do not assume caseId is globally unique across tenants.

### 11.4 VVN01 P1 — Docker Compose production-profile activation

**Executable work:**
- Production profile must be explicit and non-default.
- Automated config validation must show local/test mode does not silently activate production settings.
- Missing required production secrets/config must fail closed.
- Document safe validation commands only.

**Boundary:** Configuration validation only; no deployment, real credential insertion or production service start.

### 11.5 UDE P1 — signed audit checkpoint

**Executable work:**
- Verify checkpoint store and signature-verifier ports are backed by real test adapters, not only mocks.
- Test valid/invalid signature, altered checkpoint, wrong key ID, checkpoint rollback, tail deletion and store outage.
- Fail closed on missing checkpoint or verifier failure.

**Human approval blockers:** Signature format/algorithm, trust root, key custody, rotation/revocation and independent checkpoint-store boundary. No KMS/HSM or new service is authorized.

### 11.6 UDE P1 — atomic handoff idempotency

**Executable work:**
- Implement and integration-test a durable `HandoffIdempotencyStore` adapter within the existing UDE modules.
- Test atomic uniqueness, identical duplicate, changed-fingerprint conflict, concurrent duplicate, restart, multi-instance, rollback and replay.
- No dispatch before durable claim; ambiguous outcome requires reconciliation.

**Human approval blocker:** Key tuple, retention, expiry and retry/reconciliation semantics.

### 11.7 UDE P1 — quarantine custody and isolation

**Executable work:**
- Confirm concrete durable `QuarantineRepository` implementation; interface-only is not completion.
- Test persistence across restart, immutable custody event sequence, tenant/recipient isolation, unauthorized release, retention/legal-hold state, release approval, tamper and recovery.
- Persistence failure blocks protected handoff.

**Human approval blockers:** Tenant identity source, custody roles, retention/legal hold and release authority.

## 12. MVP PRTS issue mapping

| Work | Class | Issue |
|---|---|---|
| V-24 / V-26 active regression and policy acceptance | P0 decision integrity | [#5](https://github.com/vvn01cb-hub/vvn01/issues/5) |
| VVN01 tenant/resource authorization | P0 security boundary | [#8](https://github.com/vvn01cb-hub/vvn01/issues/8) |
| VVN01 concurrent request idempotency | P1 executable code/tests + key policy gate | [#10](https://github.com/vvn01cb-hub/vvn01/issues/10) |
| UDE signed audit checkpoint | P1 executable tests + cryptographic approval gate | [#11](https://github.com/vvn01cb-hub/vvn01/issues/11) |
| UDE durable handoff idempotency | P1 executable code/tests + key semantics gate | [#12](https://github.com/vvn01cb-hub/vvn01/issues/12) |
| UDE quarantine custody/isolation | P1 executable tests + custody policy gate | [#13](https://github.com/vvn01cb-hub/vvn01/issues/13) |
| VVN01 Compose explicit production profile | P1 configuration/test | [#14](https://github.com/vvn01cb-hub/vvn01/issues/14) |

All listed issues remain OPEN. No issue is closed by this plan update.

## 13. Reproducible execution protocol for 8 GB RAM macOS

1. Run one repository/module test workload at a time; do not run VVN01 and UDE heavy builds concurrently.
2. Pin the branch and exact commit before every run; record Java version, Gradle/Maven wrapper, Docker version, OS/architecture and test command.
3. Save sanitized stdout/stderr, test reports and CI run URL under the exact commit record. Never include secrets or raw personal data.
4. After any source change, re-read branch HEAD and run tests against that exact SHA. A result from a parent SHA does not certify the child SHA.
5. Sequence local execution: targeted test → module suite → repository suite → Compose config validation → CI. Stop at first failure and preserve its log before proceeding.
6. Record resource constraints, exit code, elapsed time and whether a process was cancelled/OOM-killed.
7. No local test or Docker build implies deployment or runtime health.

## 14. Current baseline evidence and blockers

- VVN01 `78c29cb139d64f06001957f44e454d3fd622acd6`: CI run 50620096453 FAILED in Maven because the ESIVS gate still expected disabled V-24/V-26 tests. The V-24/V-26/Routing test classes reported no failures in that run.
- VVN01 `ccb4f03030017aade65fbdd1f0aed951bfbed310`: test-only ESIVS expectation correction; CI run 50620201271 was QUEUED at register update. Verification remains NOT_TESTED / PENDING for this exact SHA until run completion.
- UDE `1722cd1a8c9ab7cf292c0d246185bb9cb0486672`: CI run 50611893788 completed SUCCESS for UDE core and JSON adapter suites. This certifies that exact commit's existing tests only; it does not certify real persistence adapters or production cryptographic key custody.
- UDE source audit: `AuditCheckpointStore`, `AuditCheckpointSignatureVerifier`, `HandoffIdempotencyStore` and `QuarantineRepository` are ports. The inspected tree contains core policy/services and tests, but no concrete durable adapters for these ports. Existing idempotency tests use lambda stores; audit-chain unit tests validate hash-chain segments, not external signed checkpoint persistence. These remain NOT_IMPLEMENTED / BLOCKED pending approved adapter contracts.
- VVN01 tenant-scoped case/event repositories and ownership checks remain NOT_IMPLEMENTED.
- VVN01 concurrent InputCenter flow currently performs read-before-analysis-before-save; it is not demonstrated as an atomic idempotent operation.

## 15. Revision history

| Version | Date | Change |
|---|---|---|
| 1.0.0 | 2026-12-20 | Establish PRTS ownership, issue-backed work queue, lifecycle, evidence contract, closure gates and initial seven remediation tasks |
| 1.1.0 | 2026-12-20 | Freeze MVP to existing VVN01/UDE remediation branches; map Article 15/16 boundaries; split executable code/tests from human approval gates; add concurrency, signed audit, quarantine, Compose and reproducibility work items |


## 16. PDS Unified System & Engine Register V1.2.1 — execution schedule

**Baseline date:** 2026-12-20  
**Execution status:** Phase 0 issue queue established; Phase 1 remote CI evidence checked; local Apple M2 8 GB execution NOT_RUN.  
**Scope:** Existing VVN01 and UDE remediation branches only. No original-branch writes, merges, production deployment, new repository/service/database, or unauthorized core decision changes.

### 16.1 Frozen scope

P2 peripheral expansion is FROZEN for this execution window: UKRD, POE, UAP, LCExt, full DESTROYER service and Script Art Academy historical recovery are deferred. Do not create or expand these systems in this run.

### 16.2 Current immutable branch baselines

The handoff SHAs are valid ancestors, not current remote branch heads. Never reset either branch backward to the handoff SHA.

| Branch | Handoff SHA | Remote HEAD at schedule verification | Relation |
|---|---|---|---|
| VVN01 remediation | 16db22814b084b7d5adc19ca905da2c4e0c24c2a | dea12709e909aad256dca9a2d027985dbcfed3e1 | Handoff SHA is ancestor; branch HEAD is 160 commits ahead |
| UDE remediation | 325b456a28880549e1fb0c1d517f59c66ac35239 | 1722cd1a8c9ab7cf292c0d246185bb9cb0486672 | Handoff SHA is ancestor; branch HEAD is 3 commits ahead |

Original branch comparison baselines:
- VVN01 `recovery/v4.5-evidence-first`: 2ba9f4b29038d030901d3b821caa9a568f501033
- UDE `ude/core-domain-v1.0`: 6afc0c2d6ab2b7e00f5e93c70ff28e3fc618febe

These are comparison anchors only. Do not write, merge or reset original branches.

### 16.3 PRTS V1.2.1 issue mapping

All 12 schedule work items carry the GitHub label `gate:policy-approval-required`. This label means approval is required; it does not mean approval has been granted.

| Schedule ID | Scope | GitHub issue |
|---|---|---|
| PRTS-P0-01 | V-24 official-claim / counter-evidence integrity | [#5](https://github.com/vvn01cb-hub/vvn01/issues/5) |
| PRTS-P0-02 | V-26 unverified evidence excluded from confidence | [#5](https://github.com/vvn01cb-hub/vvn01/issues/5) |
| PRTS-P0-03 | Routing low-confidence/high-unknown AUTO fail-closed | [#5](https://github.com/vvn01cb-hub/vvn01/issues/5) |
| PRTS-P0-04 | VVN01 18-engine direct behavior and contract tests | [#4](https://github.com/vvn01cb-hub/vvn01/issues/4) |
| PRTS-P0-05 | Written P0 policy approval record | [#15](https://github.com/vvn01cb-hub/vvn01/issues/15) |
| PRTS-P1-01 | Tenant/case ownership isolation | [#8](https://github.com/vvn01cb-hub/vvn01/issues/8) |
| PRTS-P1-02 | TerminalIngressService trusted identity binding | [#16](https://github.com/vvn01cb-hub/vvn01/issues/16) |
| PRTS-P1-03 | VVN01 concurrent idempotency and transaction atomicity | [#10](https://github.com/vvn01cb-hub/vvn01/issues/10) |
| PRTS-P1-04 | Multi-node rate limit and trusted proxy validation | [#17](https://github.com/vvn01cb-hub/vvn01/issues/17) |
| PRTS-P1-05 | Explicit non-default production Spring profile | [#14](https://github.com/vvn01cb-hub/vvn01/issues/14) |
| PRTS-P1-06 | UDE 14-port inventory, RFC 8785 and fail-closed contracts | [#18](https://github.com/vvn01cb-hub/vvn01/issues/18) |
| PRTS-P1-07 | UDE signed audit checkpoint rollback/tail-deletion tests | [#11](https://github.com/vvn01cb-hub/vvn01/issues/11) |

Existing UDE follow-up issues #12 (durable handoff idempotency) and #13 (quarantine custody) remain OPEN and are retained as related blockers, not silently closed or treated as completed by the 14-port inventory.

### 16.4 P0 policy approval gate

- P0-01 through P0-03 are approval-gated. Existing acceptance expectations are recorded, but core implementation remains blocked until an identifiable written policy approval is attached.
- Preserve the existing confidence threshold 70 for this MVP.
- Do not alter Five Evidence, Three Lens, Risk, Routing, Judge weights or semantics without separate explicit approval.
- Regression test authoring, source inspection and fail-closed negative tests may proceed without changing production decision behavior.

### 16.5 Verification evidence at current remote HEADs

- VVN01 `dea12709e909aad256dca9a2d027985dbcfed3e1`: GitHub Actions run [50620379034](https://github.com/vvn01cb-hub/vvn01/actions/runs/50620379034) completed SUCCESS. The workflow included Maven, Gradle Test, BootJar and Docker build steps.
- UDE `1722cd1a8c9ab7cf292c0d246185bb9cb0486672`: GitHub Actions run [50611893788](https://github.com/vvn01cb-hub/vvn01/actions/runs/50611893788) completed SUCCESS. This is CI evidence for the exact UDE commit only; it does not prove durable production adapters, signature key custody or production handoff.
- The VVN01 handoff SHA `16db22814b084b7d5adc19ca905da2c4e0c24c2a` also has a successful workflow run [50605225084](https://github.com/vvn01cb-hub/vvn01/actions/runs/50605225084), but the current branch HEAD is newer and must be used for current acceptance.
- UDE handoff SHA `325b456a28880549e1fb0c1d517f59c66ac35239` has a successful pull-request workflow run [50601475605](https://github.com/vvn01cb-hub/vvn01/actions/runs/50601475605); current branch HEAD evidence is the run above.

### 16.6 Local hardware and execution limitations

Apple M2 / 8 GB local clean-checkout execution is NOT_RUN because this session has no access to the user's local Mac. GitHub Actions clean-checkout CI is not a substitute for local Mac resource/OOM acceptance. Local execution must be serial, exact-SHA pinned, logged and stopped at first failure.

### 16.7 Outstanding blockers

- Written P0 policy approval is still required before any V-24/V-26/Routing core behavior change.
- VVN01 tenant/resource authorization, terminal identity binding, multi-node rate limiting/proxy trust and concurrent idempotency remain open. Transaction rollback atomicity was added and verified at commit `05c8ccf9b505a22b77d8947f3047701430ffc769` (CI run 50621809143); do not confuse this with concurrent idempotency.
- UDE 14-port inventory requires source-backed status and direct RFC 8785/outage tests; interface-only ports remain incomplete.
- Signed audit checkpoint tail-deletion/rollback protection requires approved signature format/trust root and a real verifier/store test adapter.
- Docker Compose profile validation is not yet evidenced by this schedule update.
- No local M2 test run, deployment or runtime health is claimed.

### 16.8 Revision record

| Version | Date | Change |
|---|---|---|
| 1.2.1 | 2026-12-20 | Add the 12-item PRTS execution mapping, freeze P2 expansion, reconcile handoff SHAs with current remote HEADs, record exact CI evidence and local Mac execution limitation. |


## 16.9 Post-baseline P1 test and atomicity updates

The following updates occurred after the initial V1.2.1 schedule baseline. They do not change the frozen P0 decision policy:

- VVN01 commit `cec7d63ed689a9bd608663b30f8c4a9384b85b42`: added a test proving caller-supplied `X-Forwarded-For` cannot rotate the current rate-limit identity; exact CI run [50621168081](https://github.com/vvn01cb-hub/vvn01/actions/runs/50621168081) SUCCESS. Multi-node shared rate limiting remains unresolved.
- VVN01 commit `7965f6da0f80d3ea6d71d3969676e9e426589505`: added terminal endpoint missing/invalid Basic credential rejection tests; exact CI run [50621366055](https://github.com/vvn01cb-hub/vvn01/actions/runs/50621366055) SUCCESS. Trusted terminal identity-to-case/tenant binding remains unresolved.
- VVN01 test-first commit `9bade6f073cf36cb27e226ed4b4e78c4e0cb2741` reproduced an atomic rollback defect: a synthetic audit failure left a case row persisted. The failing test was corrected and retained.
- VVN01 commit `05c8ccf9b505a22b77d8947f3047701430ffc769`: added a Spring transaction boundary to all public InputCenter analysis entry points. The rollback regression passed; exact CI run [50621809143](https://github.com/vvn01cb-hub/vvn01/actions/runs/50621809143) SUCCESS for Maven, ESIVS catalog, Gradle Test, BootJar and Docker build.
- PRTS-P1-03 remains OPEN because concurrent duplicate analysis/idempotency, key tuple, retention and conflict semantics remain unresolved. Only case/event/audit rollback atomicity is VERIFIED at the exact commit above.
- The 18-engine catalog contains 18 unique engine IDs; JudgeEngine is still marked INDIRECT pending a direct suite. ESIVS repeated tests already define 250 isolated repeats, 100 pipeline repeats, 8×25 concurrent calls and 26 required Spring components plus CargoAiGateway. These are functional repeatability tests, not a measured soak/latency/resource benchmark.
- Local Apple M2 / 8 GB execution remains NOT_RUN. GitHub Actions success does not certify local memory/OOM behavior.
