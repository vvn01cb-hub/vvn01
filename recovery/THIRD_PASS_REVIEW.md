# VVN01 V4.5 Evidence-First — Third-Pass Review
Date: 2026-12-20
Reviewed ref: recovery/v4.5-evidence-first
Reviewed through: API authentication hardening commits on recovery/v4.5-evidence-first
Scope: source-level review of pipeline, API boundary, routing, persistence, event ledger, security filters, configuration, migrations and available tests.

## Executive result
**NOT READY FOR MERGE OR PRODUCTION.** The branch's existing CI success confirms that the configured Maven/Gradle/Docker build steps completed on the GitHub runner. It does not establish security readiness, correctness under concurrency/failure, independent source verification, or production suitability.

## Findings

### F-01 — API authentication added; per-user/per-case authorization remains absent
- Status: **PARTIAL**
- Evidence:
  - Added `spring-boot-starter-security` to both Maven and Gradle builds.
  - Added `ApiSecurityConfig`: all `/api/**` endpoints require HTTP Basic authentication; API sessions are stateless.
  - Production profile requires externally supplied `SCAMTRUTH_API_USERNAME` and `SCAMTRUTH_API_PASSWORD`; README documents TLS and secret-manager expectations.
  - CORS now permits the `Authorization` header.
  - Added `ApiSecurityConfigTests` to assert anonymous case reads return HTTP 401.
- Remaining risk: this is one shared service account, not individual identity or per-case ownership enforcement. A valid shared credential can still read any case ID.
- Required: add an identity provider / service-token model and enforce tenant or case ownership before multi-user exposure. Keep the production credential outside source control.

### F-02 — Evidence and lens engines are primarily keyword heuristics
- Status: **PARTIAL**
- Evidence:
  - `FiveEvidenceEngine`, `ThreeLensEngine`, and `ScamDnaEngine` classify by fixed `String.contains` keyword lists.
  - The source label for some findings is `INPUT_TEXT`; no independent source verification occurs in these classes.
  - Five-evidence code contains useful caveats that absence of a signal is not proof of safety, but several absent-signal findings are still marked `CONTRADICT`.
- Risk: negation, quotation, sarcasm, context, impersonation, misspellings, multilingual content and benign discussion may be misclassified. A text claim about an official source is not independent source evidence.
- Required: distinguish observed text, externally verified facts, inferred signals and unknowns in the schema; add adversarial and benign contrast tests; ensure absence of keywords cannot be interpreted as verified counter-evidence.

### F-03 — Non-atomic case creation and event-ledger writes
- Status: **FAIL**
- Evidence:
  - `InputCenter.analyze(CanonicalInput)` writes INPUT_RECEIVED before checking whether a case already exists; later writes judgment events, saves the case, then writes audit.
  - These operations are not enclosed in a visible transaction boundary.
  - `JdbcCaseRepository.save` handles duplicate-key insert races by returning the existing row, but the pipeline/event writes may already have occurred for the losing request.
- Risk: partial event histories, duplicate judgment-created events, or ledger/case/audit divergence when requests race or an intermediate operation fails.
- Required: define idempotency semantics and transaction boundaries; use an outbox or transactionally persisted event strategy; test duplicate concurrent submissions and injected database failures.

### F-04 — Rate limiter is process-local and has unbounded key retention
- Status: **PARTIAL — local safeguards improved**
- Evidence:
  - `RateLimitFilter` now initializes the first request at count zero before incrementing, correcting the previous off-by-one behavior.
  - The in-memory key map now purges stale minute entries at its capacity threshold and uses a shared overflow bucket when the key limit is reached.
  - `RateLimitFilterTests` covers first-request allowance, limit enforcement and non-API bypass.
- Remaining risk: limits remain process-local and cannot enforce a unified quota across multiple application instances. Remote address behavior behind proxies still requires deployment-specific configuration.
- Required: use a shared expiring limiter for multi-instance deployment and verify trusted proxy behavior.

### F-05 — Current tests do not establish security, resilience or concurrency properties
- Status: **PARTIAL**
- Evidence:
  - Reviewed `JudgmentPipelineTests` cover a representative high-risk message, an OTP/package scenario, SEO isolation, and assistive Cargo behavior.
  - Added anonymous-access rejection coverage and rate-limit boundary tests. No reviewed tests yet establish authenticated cross-case isolation, concurrent idempotency, transaction rollback, event-ledger consistency under failure, or parser adversarial coverage.
- Required: add tests for all F-01 through F-04, plus benign/ambiguous/negated/adversarial inputs and persistence failure modes.

### F-06 — Cargo integration is not demonstrated as a live production adapter
- Status: **PARTIAL / NOT VERIFIED**
- Evidence:
  - The pipeline correctly comments that Cargo AI output is assistive only and not a verdict.
  - The repository includes `NoopCargoAiGateway`; the reviewed test injects a test lambda. A live authenticated Cargo connector, timeout/retry policy, data minimization, and production wiring were not established in this review.
- Required: document the active production implementation and credentials boundary; keep external model output untrusted and non-authoritative; test timeout, failure, malformed output and privacy controls.

### F-07 — Production deployment/security posture not verified
- Status: **NOT VERIFIED**
- Evidence:
  - `application-prod.properties` externalizes database credentials and suppresses server error details, which is positive.
  - This source review did not establish TLS termination, secret-manager integration, database least privilege, backup/restore, monitoring, retention/deletion policy, or deployment network isolation.
- Required: deployment runbook and environment-level verification before production use.

## Confirmed positives
- `RoutingEngine` defaults unknown/null risk levels to HUMAN_FIRST.
- `JudgeEngine` retains a cautious conclusion for the unknown/default risk case.
- Pipeline code explicitly treats Cargo AI as assistive, not as evidence or a verdict.
- SEO keyword metadata is tested not to alter risk judgment.
- Security headers are set by `SecurityHeadersFilter`.
- API routes now require HTTP Basic authentication; production credentials are externalized and the CORS allow-list includes `Authorization`.
- Rate limiting now has a corrected first-request count and bounded in-process key retention, with unit tests for the boundary.
- CI run 50540306789 succeeded for head 51ebd4dd90aab53401cf1aa592a4e45c71c6d5ed (Maven tests, Gradle tests, BootJar and Docker build as recorded by the workflow run).

## Follow-up CI note
- Added a per-ref GitHub Actions concurrency group with `cancel-in-progress: true` so stale queued runs are superseded by the latest branch state.
- This is CI queue management only; it does not change test coverage or the application runtime.

## Review disposition
- Merge readiness: **FAIL — keep PR as draft; do not merge**.
- Production readiness: **NOT ESTABLISHED**.
- Main branch: must remain unchanged.
- This report is a source-level review of the recovered text-source branch, not a byte-for-byte verification of the unavailable original ZIP and not an independent clean-room reproduction of every build.
- No scoring thresholds, safety policies, or judgment rules were changed during this review.
- Authentication hardening is a baseline only; do not treat the shared account as complete tenant authorization.
- CI workflow now cancels superseded runs on the same ref to prevent a backlog from repeated commits. The latest workflow run for the final review head must still complete successfully before these changes are considered build-verified.
