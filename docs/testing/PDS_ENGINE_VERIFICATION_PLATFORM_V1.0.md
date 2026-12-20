# PDS Engine & System Verification Platform (ESVP) V1.0

- ID: PDS-ESVP-001
- Status: IMPLEMENTED IN VVN01 TEST HARNESS / CI EXECUTION PENDING
- Owner: PDS Quality & Acceptance domain (independent verification responsibility)
- Runtime boundary: repository test process and CI runner only; no production API endpoint
- Scope: VVN01 engine catalog and linked analysis pipeline, with future adapter contracts for separately owned PDS/UDE/UKRD/NIRA and independent systems

## 1. Purpose and authority

ESVP is the independent quality-verification system for proving that registered engines and systems are implemented, testable, correctly separated and correctly connected. It does not make anti-scam judgments, alter evidence/risk/confidence/routing policies, grant access, or authorize production deployment.

The platform must expose empty implementations, missing test suites, disabled acceptance cases, broken contracts, unregistered dependencies and incomplete linked pipelines as explicit gaps. A class, interface, route, button, mock, successful compile or design document alone is never acceptance evidence.

## 2. Execution modes

Run from the VVN01 repository root:

| Command | Scope |
|---|---|
| `bash scripts/verify-engine.sh --all` | Complete Maven test suite |
| `bash scripts/verify-engine.sh --catalog` | Engine registry, implementation shape and non-empty test-suite mapping |
| `bash scripts/verify-engine.sh --linked` | End-to-end linked JudgmentPipeline tests |
| `bash scripts/verify-engine.sh <engine-id>` | One engine's mapped functional test class/method |

The current 18-engine IDs are listed by `bash scripts/verify-engine.sh --help`. The platform's catalog gate is separate from functional test execution; run the full suite for overall repository acceptance.

## 3. Verification layers

1. **Existence and implementation shape:** registered class resolves, is concrete, and exposes public behavior methods.
2. **Single-engine functional tests:** deterministic positive, negative, boundary and malformed-input behavior.
3. **Contract tests:** input/output shape, null/invalid handling, unknown preservation, provenance and trace continuity.
4. **Linked pipeline tests:** adjacent engines receive compatible inputs/outputs; decision, evidence pack, trace and safe guidance remain consistent.
5. **Adversarial/regression tests:** contradictions, quoted text, negation, mixed intent, incomplete context, replay, invalid IDs, malformed payloads and unexpected exceptions.
6. **Security/privacy tests:** masking, least privilege, tenant/resource isolation, egress denial, audit redaction and fail-closed behavior.
7. **Independent acceptance:** exact commit, environment, test-data version, execution log/artifact and reviewer are recorded separately from implementation status.

## 4. Current VVN01 18-engine coverage map

| Engine | Responsibility | Current test mapping | Coverage state |
|---|---|---|---|
| FiveEvidenceEngine | Five evidence groups | EngineContractSmokeTests | DIRECT |
| ThreeLensEngine | Logic, psychology and manipulation signals | EngineContractSmokeTests | DIRECT |
| ScamDnaEngine | Scam structure signals | EngineContractSmokeTests | DIRECT |
| FactExtractionEngine | Facts, speakers, actions and context | FactExtractionEngineTests | DIRECT |
| CounterEvidenceEngine | Counter-evidence and alternatives | EngineContractSmokeTests | DIRECT; V-24 policy cases blocked |
| UnknownEngine | Unknown and missing verification | EngineContractSmokeTests | DIRECT; V-24 policy cases blocked |
| ConfidenceEngine | Evidence confidence | ConfidenceEngineTests | DIRECT; V-26 policy case blocked |
| JudgeEngine | Internal decision composition | JudgmentPipelineTests | INDIRECT; dedicated direct suite still required |
| AttackChainEngine | Ordered attack chain | EngineContractSmokeTests | DIRECT |
| MoneyFlowEngine | Payment/fee/withdrawal clues | EngineContractSmokeTests | DIRECT; no bank-statement ingestion or transaction graph acceptance |
| ScamTypeEngine | Multi-type classification | EngineContractSmokeTests | DIRECT |
| KeywordEngine | Keyword signals | KeywordEngineTests | DIRECT |
| ReferenceCheckEngine | Reference identifiers and verification state | EngineContractSmokeTests | DIRECT; no live source verification acceptance |
| VerificationActionEngine | Human verification guidance | EngineContractSmokeTests | DIRECT |
| CoreOptimizationEngine | Preflight and high-value signal extraction | EngineContractSmokeTests | DIRECT |
| RiskEngine | Risk score and level | RiskEngineTests | DIRECT |
| RoutingEngine | AUTO / HUMAN_REVIEW / HUMAN_FIRST routing | RoutingEngineTests | DIRECT |
| IntegrationIntegrityEngine | Canonical input, trace and AI advisory integrity | IntegrationIntegrityEngineTests | DIRECT for canonical-input validation; AnalysisResult overload needs additional coverage |

Coverage states are deliberately narrower than system acceptance. DIRECT means a dedicated engine test mapping exists, not that every edge case, policy or runtime has passed. INDIRECT means only exercised through a linked test. BLOCKED means a required test is intentionally disabled pending an approved policy/contract. No state implies deployment or production health.

## 5. Explicit policy blockers

- Three V-24 cases remain disabled in `DecisionIntegrityAcceptanceTests`.
- One V-26 case remains disabled in `ConfidenceEngineTests`.
- The catalog gate asserts these four disabled cases remain visible and cannot silently disappear from acceptance reporting.
- No Five Evidence, Three Lens, Confidence, Risk, Routing or Judge policy is changed by this platform.

## 6. Independence and responsibility boundaries

- ESVP owns test catalog completeness, execution orchestration, result evidence and gap reporting.
- Each engine owner owns the engine's implementation and its domain contract.
- PDS owns cross-system registry, version/provenance and integration acceptance coordination.
- UDE owns canonical exchange and handoff contract validation.
- Independent QA reviews evidence; implementers cannot self-waive failed tests.
- Human approval remains required for policy changes, external system access, production data and release.

## 7. Non-empty interaction and anti-placeholder acceptance

A user-facing capability is not accepted merely because a route or button exists. Its test must demonstrate:
- the control is discoverable and has a real action handler;
- valid input produces a meaningful state change or result;
- invalid input produces a safe, visible error;
- loading, empty, timeout and permission-denied states are handled;
- output is traceable to a real engine/service result;
- no mock/demo data is presented as live data.

This VVN01 repository currently contains no verified frontend application entry point. ESVP therefore provides CLI and CI verification only; it does not claim to provide a browser dashboard or clickable UI. A future frontend repository must register every page/action and add browser-level tests before UI acceptance.

## 8. Acceptance record requirements

Every run records:
- repository, branch and exact commit SHA;
- execution profile (single engine, catalog, linked pipeline, full suite);
- Java/Maven/Gradle/Docker versions and OS/architecture;
- test corpus/version and synthetic-data designation;
- executed, passed, failed, skipped and blocked counts;
- logs/artifacts and failure classification;
- independent reviewer and approval state.

CI success is scoped to its exact commit and workflow. Tests that are skipped or disabled are never counted as passed. Unit tests and mocks do not prove third-party sandbox, multi-tenant, production, security penetration or cross-repository integration acceptance.

## 9. Initial release gate

- Catalog gate: all 18 engine implementations resolve and map to active tests.
- Functional gate: full Maven suite passes with no unexpected failures.
- Linked gate: JudgmentPipeline tests pass.
- Policy gate: disabled V-24/V-26 cases remain reported as blocked, not passed.
- Security gate: existing security tests pass, with documented gaps retained.
- Cross-system gate: PDS/UDE/UKRD/NIRA and separately owned systems require their own exact-commit test evidence and authorized sandbox integration.

Initial status: test harness source added; CI execution pending. No deployment or runtime claim.
