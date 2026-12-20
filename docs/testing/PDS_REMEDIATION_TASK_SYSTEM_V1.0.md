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

## 9. Revision history

| Version | Date | Change |
|---|---|---|
| 1.0.0 | 2026-12-20 | Establish PRTS ownership, issue-backed work queue, lifecycle, evidence contract, closure gates and initial seven remediation tasks |
