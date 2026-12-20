# Engine Stress & Integration Verification System (ESIVS) V1.0.1

- System ID: PDS-ESIVS-001
- Status: IMPLEMENTED IN TEST SCOPE / EXACT-COMMIT CI VERIFICATION PENDING
- Owner: Project Data Scanner Quality & Acceptance domain
- Target branch: `work/pds-vvn01-parallel-remediation-2026-12-20`
- Boundary: test-only; no production DB, external AI endpoint, bank API, 165 submission, or production configuration mutation.

## 1. Purpose and independence

ESIVS is the independent verification subsystem. It is not owned by the engines under test and does not allow an engine to self-certify. It runs isolated, linked, full-system, stress-repeatability, security and UI-operation tests; records evidence; and classifies readiness at engine, chain and system levels.

A class name, Spring bean, interface, button, route, mock, or documentation entry is not proof of working behavior. Acceptance requires executable behavior assertions and successful evidence on the exact commit. A test being present is not the same as a test passing.

ESIVS does not make anti-scam judgments, alter Five Evidence, Three Lens, Confidence, Risk, Routing or Judge policies, grant permissions, or authorize production deployment.

## 2. Test modes

| Mode | Command | Scope |
|---|---|---|
| ISOLATED | `bash scripts/verify-engine.sh <engine-id>` | One engine's named behavior test |
| CATALOG | `bash scripts/verify-engine.sh --catalog` | All 18 engine implementations and exact test-method mappings |
| LINKED | `bash scripts/verify-engine.sh --linked` | Full linked JudgmentPipeline suite |
| FULL_SYSTEM | `bash scripts/verify-engine.sh --all` | Full Maven test suite, including security/integration tests and ESIVS |
| STRESS | Maven full suite | 250 repeated isolated-engine executions and 100 linked-pipeline executions in EngineVerificationSystemTests |
| SECURITY | Maven full suite | Masking, egress policy primitive, API security, rate-limit and ingress tests |
| UI/OPERATION | BLOCKED | Frontend entry point not present in inspected VVN01 tree; no button/page acceptance claim |

## 3. Executable components

1. `EngineVerificationSystemTests`
   - Spring Boot application-context test proving 26 required engine/system components are real, constructible beans.
   - 250 repeated isolated executions across fact extraction, evidence collection, Five Evidence, Three Lens, Scam DNA, attack chain, money flow, scam type, reference check, unknowns, verification guidance and safety guidance.
   - 100 linked `JudgmentPipeline` executions with evidence-pack and decision consistency assertions.
   - Risk-routing boundary checks for scores 0–100 and fail-safe unknown routing.
2. `EngineVerificationCatalogTests`
   - Registry contains exactly 18 unique engine IDs and implementation class names.
   - Every registered implementation resolves to a concrete class with public behavior methods.
   - Every engine maps to a named, active JUnit behavior test method; an empty or disabled test cannot satisfy the mapping.
   - JudgeEngine is explicitly marked INDIRECT until a direct JudgeEngine suite is added.
   - Three V-24 and one V-26 disabled policy cases remain visible as blocked, never passed.
3. `IntegrationIntegrityEngineTests`
   - Direct tests for canonical input acceptance and rejection of null, missing identity/trace fields and blank text.
   - The AnalysisResult overload still needs additional direct coverage.
4. Existing `EngineContractSmokeTests`, engine-specific suites, security, terminal, integration and pipeline suites remain part of the complete Maven/Gradle CI.

## 4. VVN01 18-engine responsibility and coverage matrix

| Engine | Responsibility boundary | Direct test mapping | Current status |
|---|---|---|---|
| FiveEvidenceEngine | 事證、源證、理證、心證、反證分類 | EngineContractSmokeTests | DIRECT |
| ThreeLensEngine | 邏輯、犯罪心理、操控／行為意圖訊號 | EngineContractSmokeTests | DIRECT |
| ScamDnaEngine | 詐騙結構與攻擊特徵 | EngineContractSmokeTests | DIRECT |
| FactExtractionEngine | 事實、說話者、對象、行動與語境 | FactExtractionEngineTests | DIRECT |
| CounterEvidenceEngine | 反證與替代解釋 | EngineContractSmokeTests | DIRECT；V-24 政策案例 BLOCKED |
| UnknownEngine | 未知、缺失資訊與查證缺口 | EngineContractSmokeTests | DIRECT；V-24 政策案例 BLOCKED |
| ConfidenceEngine | 證據支持度、未知與矛盾信心評估 | ConfidenceEngineTests | DIRECT；V-26 政策案例 BLOCKED |
| JudgeEngine | 依既有政策組合決策結果 | JudgmentPipelineTests | INDIRECT；需獨立 Judge 測試 |
| AttackChainEngine | 攻擊階段與順序關係 | EngineContractSmokeTests | DIRECT |
| MoneyFlowEngine | 付款、費用升級、提款阻礙線索 | EngineContractSmokeTests | DIRECT；不是銀行對帳單匯入或真實交易圖 |
| ScamTypeEngine | 多類型詐騙分類 | EngineContractSmokeTests | DIRECT |
| KeywordEngine | 關鍵詞與正規化訊號 | KeywordEngineTests | DIRECT |
| ReferenceCheckEngine | 來源識別線索與驗證狀態 | EngineContractSmokeTests | DIRECT；未證明即時官方來源驗證 |
| VerificationActionEngine | 人工查證行動規劃 | EngineContractSmokeTests | DIRECT |
| CoreOptimizationEngine | 輸入前置檢查、正規化與高價值訊號 | EngineContractSmokeTests | DIRECT |
| RiskEngine | 風險分數與等級 | RiskEngineTests | DIRECT |
| RoutingEngine | AUTO／HUMAN_REVIEW／HUMAN_FIRST 路由 | RoutingEngineTests | DIRECT |
| IntegrationIntegrityEngine | CanonicalInput、追蹤鏈與 AI 輔助完整性 | IntegrationIntegrityEngineTests | PARTIAL DIRECT；AnalysisResult overload 待補 |

DIRECT 只代表存在具名直接行為測試，不代表全部邊界、政策與外部整合已驗收。INDIRECT 不可冒稱直接驗收。BLOCKED 不得計入 PASSED。

## 5. Known acceptance blockers

- Three V-24 tests remain disabled in `DecisionIntegrityAcceptanceTests`.
- One V-26 test remains disabled in `ConfidenceEngineTests`.
- JudgeEngine has only linked pipeline coverage, not a dedicated direct test class.
- IntegrationIntegrityEngine's AnalysisResult overload is not yet directly tested.
- CargoAiGateway has a Noop implementation only; no remote transport is verified.
- ExternalDataEgressPolicy is a standalone policy primitive and is not wired to an active outbound transport.
- Identity/tenant-scoped ownership and authorization remain unresolved.
- RateLimitFilter is in-memory and single-instance; distributed quotas are not certified.
- No frontend entry point was found in the inspected VVN01 repository tree. UI/button/page acceptance is BLOCKED.
- MoneyFlowEngine does not yet ingest real bank statements or build independently verified transaction graphs.

## 6. Stress limits and what the tests do not prove

250 isolated repeats and 100 linked pipeline repeats detect basic repeatability, deterministic invariants and some state leakage. They are not throughput/latency benchmarks, concurrent load tests, multi-node tests, long-duration soak tests, chaos tests, penetration tests, or real browser end-to-end tests.

Future non-production stress profiles:
1. Load: ramped concurrency, throughput, p50/p95/p99 latency, error rate, CPU and memory.
2. Soak: sustained execution to detect leaks, queue growth and degradation.
3. Fault injection: timeout, dependency unavailable, malformed response, database interruption and partial failure.
4. Security negatives: missing identity, cross-tenant access, unapproved endpoint, unmasked payload and rate-limit bypass.
5. Regression corpus: scam-positive, benign lookalike, negation, quoted speech, sarcasm/context, multilingual variants, counter-evidence and unknowns.

Only synthetic fixtures and authorized isolated environments are permitted. No production load, production data or third-party endpoint tests are enabled.

## 7. Responsibility boundaries

- ESIVS owns test catalog completeness, execution orchestration, evidence and gap reporting.
- Each engine owner owns implementation and domain contract; ESIVS cannot rewrite engine policy.
- PDS owns cross-system registry, version/provenance and integration acceptance coordination.
- UDE owns canonical exchange, validation and controlled handoff contracts.
- PRTS owns durable remediation work items, dependencies, approval states and independent retest tracking; it does not execute or self-certify tests.
- Independent QA reviews evidence; implementers cannot waive their own failures.
- Human approval remains required for policy changes, external access, production data and release.

## 8. Execution evidence contract

Each run records repository, branch, exact commit, execution mode, Java/Maven/Gradle/Docker versions, OS/architecture, synthetic fixture version, ruleset version, started/finished times, executed/passed/failed/skipped/blocked counts, sanitized logs/artifacts and independent reviewer.

Never include raw passwords, OTPs, full bank/card identifiers, unmasked conversations, access tokens or private keys in reports.

A successful Maven run is not equivalent to UI acceptance. A successful pipeline test is not equivalent to isolated engine acceptance. A component bean check is not proof of correct semantics. CI success is limited to its exact commit and workflow.

## 9. Initial release gate

- Catalog: all 18 engines resolve and map to exact active behavior tests.
- Isolated: all direct engine tests pass; JudgeEngine's indirect status remains explicit.
- Linked/full system: JudgmentPipeline and complete suite pass.
- Policy: V-24/V-26 remain blocked until approved policies and trusted-source contracts exist.
- Security: existing tests pass with documented gaps retained.
- Cross-system: PDS/UDE/UKRD/NIRA and other separately owned systems require their own source, exact-commit CI, contracts and authorized sandbox evidence.
- UI: remains BLOCKED until the actual frontend repository and real user actions are identified.

## 10. Revision history

| Version | Date | Change |
|---|---|---|
| 1.0.0 | 2026-12-20 | Initial isolated, linked, stress, security and UI verification design |
| 1.0.1 | 2026-12-20 | Consolidate the 18-engine catalog, named test-method mapping, per-engine CLI runner and explicit ESIVS/PRTS separation |
