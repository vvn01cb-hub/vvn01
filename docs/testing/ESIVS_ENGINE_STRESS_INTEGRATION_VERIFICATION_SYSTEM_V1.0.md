# Engine Stress & Integration Verification System (ESIVS) V1.0

- Status: IMPLEMENTED IN TEST SCOPE / CI VERIFICATION PENDING
- Owner: Project Data Scanner verification domain
- Target branch: `work/pds-vvn01-parallel-remediation-2026-12-20`
- Boundary: test-only; no production DB, external AI endpoint, bank API, 165 submission, or production configuration mutation.

## 1. Purpose

ESIVS is an independent verification subsystem. It does not belong to the engines under test and does not allow an engine to self-certify. Its job is to execute tests, record evidence, and classify readiness at engine, chain, and system levels.

A class name, Spring bean, interface, button, route, or documentation entry is not proof of working behavior. A target is accepted only when its declared behavior is exercised by an executable test and the exact commit's CI result is successful.

## 2. Test modes

| Mode | Scope | Minimum proof |
|---|---|---|
| ISOLATED | One engine at a time | Direct invocation, normal input, boundary input, malformed/empty input where contract allows, output invariants |
| LINKED | Engine dependency chain | Upstream output reaches intended downstream consumer; data and trace consistency |
| FULL_SYSTEM | InputCenter → pipeline → result | End-to-end result, evidence pack, decision consistency, persistence boundary |
| STRESS | Repeated isolated and linked execution | Repeated calls, deterministic invariants, no unexpected null/exception/state leakage |
| SECURITY | Masking, egress, auth, rate limit, audit | Positive and negative controls; unauthorized paths fail closed |
| UI/OPERATION | Every user-visible entry point | Real click/action reaches real backend capability and returns observable result; no inert placeholder |

## 3. Initial executable suite

`EngineVerificationSystemTests` provides:
- Spring bean existence/constructibility checks for 26 core engines and system services.
- 250 repeated isolated executions across fact extraction, evidence collection, Five Evidence, Three Lens, Scam DNA, attack chain, money flow, scam type, reference check, unknowns, verification guidance, and safety guidance.
- 100 complete linked JudgmentPipeline executions with evidence-pack / decision consistency assertions.
- Routing boundary checks from 0 to 100 and fail-safe unknown routing checks.

Existing `EngineContractSmokeTests` adds direct behavior assertions for 11 engines. Existing engine, security, terminal, integration and pipeline suites remain part of Maven/Gradle CI.

Important: repeated deterministic JUnit execution is not a substitute for a throughput/latency benchmark, multi-node load test, soak test, chaos test, penetration test, or real UI end-to-end test. Those remain separate acceptance gates.

## 4. Result contract

Every execution report should carry:
- run ID, exact commit SHA, branch, build tool and Java version;
- target ID and target version;
- mode, input fixture ID (never raw sensitive production data), start/end time;
- expected behavior, observed behavior, assertions, pass/fail/blocked;
- exception category and sanitized diagnostic;
- engine dependency chain and downstream impact;
- test corpus version and policy/ruleset version;
- artifact/log reference and reviewer sign-off where required.

Never log raw passwords, OTPs, full bank/card identifiers, or unmasked conversations in test reports. Use synthetic fixtures.

## 5. Acceptance states

- NOT_INVENTORIED: no source or contract evidence yet.
- SOURCE_ONLY: source exists but no direct executable test.
- TEST_WRITTEN: executable test exists, not yet passed on exact commit.
- TESTED: test ran, result recorded.
- VERIFIED: all required assertions pass on exact commit and required linked tests pass.
- BLOCKED: dependency, contract, environment, or permissions prevent valid testing.
- FAILED: executable assertion or build failed.

A successful Maven run is not equivalent to UI acceptance. A successful Pipeline test is not equivalent to isolated engine acceptance. A component bean check is not proof of correct semantics.

## 6. Current known gaps

- UI/frontend entry points are not present in the inspected VVN01 repository tree. Therefore ESIVS cannot honestly certify button-by-button user interaction yet.
- Cargo AI gateway has a Noop implementation only; no remote transport is verified.
- ExternalDataEgressPolicy exists as a policy primitive but is not wired to an active remote transport call site.
- Identity/tenant-scoped ownership and authorization remain unresolved.
- Current RateLimitFilter is in-memory and single-instance; this suite does not certify distributed quotas.
- No production traffic, production data, or external service is used by ESIVS.

## 7. Future stress profiles (controlled non-production only)

1. Load: ramped concurrency, throughput, p50/p95/p99 latency, error rate, CPU/memory.
2. Soak: sustained run to detect leaks, queue growth, and degradation.
3. Fault injection: timeout, dependency unavailable, malformed response, database interruption, partial failure.
4. Security negative tests: missing identity, cross-tenant access, unapproved endpoint, unmasked payload, rate-limit bypass.
5. Regression corpus: scam-positive, benign lookalike, negation, quoted speech, sarcasm/context, multilingual variants, counter-evidence and unknowns.

No production load or third-party endpoint tests are enabled by this specification. They require an explicitly approved isolated environment and synthetic data.

## 8. Non-interference rules

ESIVS may report defects and block release. It may not silently change Five Evidence, Three Lens, Risk, Confidence, Routing, or Judge weights, thresholds, reason codes, or authority. Remediation requires a separate approved code change and regression evidence.
