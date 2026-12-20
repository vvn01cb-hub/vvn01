# PDS Unified System & Engine Register V1.1

**Status:** Consolidated architecture / requirement baseline — not a deployment claim  
**Date:** 2026-12-20  
**Applies to:** Project Data Scanner (PDS), VVN01, UDE, independent governance, security, safety, maintenance, research and quality domains.  
**Supersedes for coordination purposes:** conflicting placement/count statements in earlier draft registers. Original documents and source branches remain preserved.

## 1. Purpose and status rules

This register consolidates systems and engines the founder has explicitly requested, plus the source-backed VVN01/UDE architecture. A requested system remains in scope even when source code, tests, deployment or runtime evidence do not yet exist.

Every entry must carry independent status dimensions:

- **Requirement:** REQUESTED / APPROVED / NEEDS_DEFINITION
- **Implementation:** NOT_FOUND / INTERFACE_ONLY / PARTIAL / IMPLEMENTED
- **Verification:** NOT_TESTED / TESTED / VERIFIED / FAILED
- **Deployment:** NOT_DEPLOYED / STAGING / DEPLOYED / SUSPENDED / QUARANTINED
- **Runtime:** UNKNOWN / HEALTHY / DEGRADED / UNAVAILABLE

Never infer one dimension from another. A user-requested system is not “nonexistent” because it is unimplemented. A design document is not code. A passing unit test is not production acceptance. A successful CI run is limited to its exact commit and workflow.

## 2. Governance and integration hierarchy

Human ethical authority and accountable human approval remain supreme for consequential actions. TCGC is the common governance charter and policy baseline.

PDS is the integration governance and coordination core. It owns the system catalogue, source/version/provenance traceability, dependency graph, integration contracts, cross-system acceptance ledger and gap register. PDS does not replace specialist judgment, own every domain's data, grant permissions, or unilaterally command independent departments.

NIRA is the natural-language intent recognition, task decomposition, capability matching and collaboration coordinator. Its separately testable capabilities are IntentUnderstandingEngine, ContextAnalysisEngine, RequirementDecompositionEngine, EngineCapabilityRegistry, EngineMatchingEngine, CollaborationPlanner, AuthorityPrecheckEngine, ExecutionStateMonitor, UnifiedResponseEngine and UnfulfilledRequirementDetector. EDR (Engine Descriptor/Registry Discovery) remains registry/descriptor discovery functionality inside NIRA, not a separate user-facing engine-call requirement. NIRA cannot grant access, approve high-impact actions, expand its own authority, override a specialist engine, or bypass human approval.

VVN01 remains the independent anti-scam analysis and adjudication product system.

UDE remains the independent data exchange, validation and controlled handoff core. Its core capabilities include CanonicalContract, SchemaValidator, ProvenanceValidator, TrustStateManager, DomainMapper, CompatibilityChecker, HandoffManager and ExchangeAuditLogger. It is the governed cross-system exchange boundary; systems must not write directly into one another's databases.

Independent oversight and control remain separate: NOD oversees, IRRS reviews, SOE observes, SEB recommends, Instructor reviews, Sentinel monitors, Guardian protects, DESTROYER performs narrowly scoped emergency containment, and human owners approve consequential release/recovery. EUVL (Engine User Value Ledger/standard) records each capability's user value, purpose, input/output, authority, limitations and truthful status.

## 3. Integrated system map

```text
HUMAN ETHICS / ACCOUNTABLE HUMAN APPROVAL
                  |
          TCGC GOVERNANCE CHARTER
                  |
       PDS GOVERNANCE & INTEGRATION CORE
       |          |              |
      NIRA     Registry       Acceptance / Provenance
       |          |              |
  +----+----------+--------------+------------------------------+
  |               |              |                              |
 VVN01           UDE       INDEPENDENT SYSTEMS & DEPARTMENTS     |
  |               |              |                              |
  |               |       Guardian / Sentinel / DESTROYER       |
  |               |       Maintenance / Recovery / Monitoring  |
  |               |       Identity / Keys / Lifecycle / Audit   |
  |               |       Cybersecurity / Child Safety          |
  |               |       Research Academy / Specialist units   |
  +---------------+--------------+------------------------------+
                  |
       VERSIONED CONTRACTS + IDENTITY
       APPROVAL + PROVENANCE + AUDIT
                  |
       CONTRACT / SECURITY / INTEGRATION TESTS
                  |
       INDEPENDENT QA + HUMAN ACCEPTANCE
```

This is a responsibility and trust-boundary map, not a claim that all boxes are deployed services.

## 4. VVN01 anti-scam system

### 4.1 Required request and judgment flow

```text
ScamInputController
        |
     InputCenter
        |
  JudgmentPipeline
        |
  +-----+-----------------------------+
  |          |          |             |
FiveEvidence ThreeLens Scam DNA   Fact Extraction
  |          |          |             |
CounterEvidence / Unknown / Reference & Verification
  |          |          |             |
Confidence   Risk Engine (independent system boundary)
                  |
             Routing Engine (independent system boundary)
                  |
              JudgeEngine
                  |
            ResultGenerator
                  |
             CaseRepository
                  |
        Audit / Provenance / Lifecycle
```

RiskEngine and RoutingEngine are independent system-level engines by explicit founder decision. They must have separate responsibility, interface/contract, versioning, tests, authorization boundaries and eventual deployment ownership. Their existing Java classes may remain embedded as transitional adapters/implementations inside the VVN01 repository until a separately approved extraction plan, stable contract, failure policy and independent acceptance exist. Do not falsely report that separate services or repositories already exist.

### 4.2 VVN01 internal computational modules

These 16 remain internal VVN01 modules at the current architecture stage; each retains a separate responsibility and test surface:

1. FiveEvidenceEngine — 事證、源證、理證、心證、反證.
2. ThreeLensEngine — 邏輯、犯罪心理、操控／行為意圖分析；不作人格診斷.
3. ScamDnaEngine — 詐騙結構與攻擊特徵辨識.
4. FactExtractionEngine — 事實、說話者、對象、行動、情境、否定語境擷取.
5. CounterEvidenceEngine — 主動尋找反證及替代解釋.
6. UnknownEngine — 缺失資訊、未驗證資訊與查證缺口.
7. ConfidenceEngine — 證據支持、矛盾、未知覆蓋與信心評估.
8. JudgeEngine — 整合分析結果並產生系統內部判斷.
9. ResultGenerator — 輸出可解釋報告，不得改寫判斷或代替人工決定.
10. AttackChainEngine — 攻擊步驟及控制鏈分析.
11. MoneyFlowEngine — 金流資訊整理；區分陳述、交易紀錄與獨立驗證資料.
12. ScamTypeEngine — 詐騙類型分類.
13. KeywordEngine — 關鍵訊號辨識；關鍵字不是證據.
14. ReferenceCheckEngine — 來源參照及查證狀態檢查.
15. VerificationActionEngine — 查證行動規劃；與 UnknownEngine 協作但保留獨立子責任、介面及測試.
16. CoreOptimizationEngine — 輸入前置檢查、正規化及高價值訊號擷取；已在 VVN01 原始碼中找到 @Service 並由 JudgmentPipeline 呼叫，不得重新設計成不存在的引擎.

### 4.3 VVN01 orchestration and adapters (not independent domain engines)

- ScamInputController, TerminalController, HealthController: ingress/API controllers.
- InputCenter: application orchestration and idempotency boundary.
- JudgmentPipeline: internal pipeline orchestration.
- TerminalIngressService: terminal input normalization; trusted terminal identity binding remains an acceptance gap.
- SafetyGateway: 165 report preparation; user confirmation required; no automatic submission.
- CargoAiGateway / NoopCargoAiGateway: optional assistive AI adapter; AI output cannot become evidence, risk override or verdict.
- IntegrationLedgerService: VVN01-local application service; does not replace independently governed Audit & Compliance.
- IntegrationIntegrityEngine: VVN01-local adapter/module pending a precise UDE/Audit contract mapping.

## 5. Independent system domains

The following are separate system boundaries. Their independent code, storage, runtime identity, secrets, CI, lifecycle and acceptance are target requirements; do not assume separate repositories/services already exist.

1. **PDS Governance & Orchestration** — system registry, dependencies, provenance, coordination and acceptance.
2. **VVN01** — anti-scam evidence analysis and judgment workflow.
3. **UDE** — canonical contracts, validation, controlled exchange and handoff.
4. **Guardian Engine** — independent system/data/account/network/asset protection and policy enforcement within approved scope; not subordinate to VVN01 or PDS.
5. **Lifecycle Engine (LCE)** — registration, versioning, retention, archive, restore, deletion workflows and custody.
6. **Identity & Approval (I&A)** — principals, roles, scoped approvals, revocation, dual control and accountable human approval evidence.
7. **Key Management & Secure Vault (KMS/KV)** — non-exportable keys, signing, rotation, revocation and recovery; private keys never stored in ordinary application databases.
8. **Language & Context Engine (LCExt)** — language, semantics, negation, quotation, speaker, temporal/domain/cultural context; no direct verdict authority.
9. **Provenance & Source Verification (PSV)** — source identity, registry, signatures, transformations and evidence provenance.
10. **Audit & Compliance (A&C)** — append-oriented audit, independently protected checkpoints, compliance and retention evidence.
11. **Quarantine Vault (QV)** — isolation, custody, integrity, retention/legal hold and governed release of affected artifacts/data.

## 6. Independent safety, security and operations systems

These are required independent responsibilities; where the founder has expressly named a separate engine, preserve it as its own system boundary.

- **DESTROYER / 破壞者引擎:** emergency circuit-breaker for other engines that are faulty, severely deficient or about to perform an irreversible unsafe action. It may render only the smallest affected function/engine scope ineffective, revoke scoped sessions/credentials where authorized, isolate execution and preserve evidence. It must never destructively delete data, erase audit, damage backups or disable unaffected systems. False-positive drills, independent monitoring, fallback, human review and governed recovery are mandatory. It is not ordinary adversarial testing and is not controlled by the engine it monitors.
- **Maintenance Engine / 維修引擎:** independent diagnosis, repair planning, controlled repair execution, regression verification and repair record. It cannot silently rewrite policy, self-approve its own repair, or release a quarantined component without independent acceptance.
- **Recovery Engine:** restore and rollback under approved recovery plans; distinct from Maintenance and DESTROYER.
- **System Health / Monitoring:** health, dependency, resource, SLO and anomaly monitoring; monitoring signals alone do not prove a breach.
- **Incident Response:** triage, containment coordination, evidence preservation, notification and post-incident review; separate from maintenance and independent QA.
- **Sentinel:** AI/tool/input/output/authority-boundary monitoring; cannot disable itself or govern other departments.
- **Guardian Hound:** package origin, dependency integrity, build provenance, backdoor indicators and software supply-chain defense.
- **PIA:** Persona Impersonation & Authentication Defense; identity, role and instruction-origin verification.
- **EIPD:** Engine Intellectual Property Defense; lawful monitoring of exposed interfaces, asset leakage and public indicators; similarity alone is not proof of infringement.
- **CIDS / 網路資訊安全部門:** cybersecurity defense for phishing/fake domains, intrusion, malware/ransomware, web/API, network, identity/account, cloud/data and software supply chain. Testing only on authorized systems.
- **EIN:** External Intelligence Network; lawful external intelligence collection, source verification, cross-source analysis and controlled exchange. EIN is not the Intelligence Arts Academy.
- **BIMS:** independent forward/reverse evidence mirrors and reconciliation; unresolved contradictions remain unresolved.
- **ANPAE / EPDE:** public naming-pattern and evasion-pattern analysis with false-association safeguards; similarity does not establish identity.
- **Quarantine Vault:** preserves fault context and chain of custody, isolates defective code/data/artifacts, supports validated repair and governed release.
- **Independent QA:** separate from the engine author, Maintenance, Guardian and the component under review.

DESTROYER containment is fail-safe but narrow: a single unverified signal must not trigger broad shutdown. Temporary containment for a substantiated imminent threat is followed by independent review; permanent retirement and restoration require authorized human approval.

## 7. Oversight, research, education and legal units

- **NOD:** independent network/security and data/investigation oversight; no law-enforcement authority and no unsupported identity attribution.
- **IRRS:** independent review, blind-review support, evidence challenge and review findings; cannot authorize execution.
- **SOE:** GlobalPerspective, BlindSpotDetection, PredictiveRisk, CrossSystemConflict, ArchitectureIntegrity and RootCauseAnalysis; read-only observation.
- **SEB:** AuthorityBalance, WorkloadBalance, ResourceBalance, FunctionOverlap, EngineConflict, RiskBalance, DependencyBalance, PriorityBalance, EngineHealthBalance and BalanceReport; recommends, does not govern departments.
- **Instructor AI / 教官系統:** six-stage review; cannot modify engines, execute/deploy, change its own authority or self-approve.
- **SLO / 系統法務官:** legal risk, creator-rights, contract/licence/privacy review and referral to qualified human counsel; not a court or lawyer substitute.
- **IADG:** department independence, non-interference, professional boundaries, challenge, dispute and dissent records.
- **SADO / human decision owner:** one accountable human owner for each consequential decision; dual control where required.
- **情報藝術學院 / Intelligence Arts Academy:** explicitly requested by the founder and therefore included in the required system catalogue. Its historical mission, department structure, authority, outputs and interfaces have not yet been recovered from available source records. Do not rename it, merge it into EIN/CIDS, or invent its duties. Mark NEEDS_DEFINITION / historical-source-recovery pending until the founder's original definition is located.
- **Human Ethics Governance:** EthicalComplianceValidator, HumanRightsProtection, EthicalConflictDetector and ethics audit.
- **TCGC governance components:** GovernanceConstitution, FounderIntentRegistry, ImmutablePolicyRegistry, ConstitutionalVersionRegistry, IntegrityVerification, SignatureVerification, AntiTampering, RecoveryProtection, PolicyEnforcement, AuthorityBoundaryGuard, CrossPlatformGovernanceGuard, ImmutableAuditLedger and GovernanceChangeHistory.

## 8. Specialized domain packs

- **CIAPS:** child-safety and intimate-image abuse protection. Highly restricted handling; no general AI access to suspected illegal imagery, no ordinary model training, metadata/hash-first evidence handling, lawful access, retention and escalation controls. Never ingest or display illegal imagery for general model analysis.
- **SLS:** senior living and long-term care support, including accessibility, daily living, service navigation, care coordination, family connection with consent, document/phone assistance and scam protection.
- **CIDS, CIAPS and SLS** are independent PDS domain packs, not VVN01 submodules.

## 9. Learning, quality and operational assurance

- AdaptiveLearningEngine
- EvaluationEngine
- FeedbackEngine
- KnowledgeManagementEngine
- RuleVersionEngine
- ModelRegistry
- AuditEngine
- ExplainabilityEngine
- LearningGovernanceEngine
- AIMG — AI model governance, versioning, evaluation, bias/quality monitoring, approval and rollback.
- SRTD — authorized red-team and defense testing in isolated environments only.
- BCDR — business continuity, backup validation, failover and disaster-recovery drills.
- DLG — data lifecycle governance, lawful purpose, minimization, retention, anonymization and deletion workflows.
- ZTIA — zero-trust identity and access.
- IAG — integration/API/interface contract governance.
- ADR — appeal, correction, dissent and human reconsideration pathways.
- SRA — operational readiness review before release.
- EAE — external-audit evidence packaging and integrity verification.
- EUVL — user-value, purpose, input/output, authority, limitation and status-transparency standard for every registry entry.

Every engine registry record must carry a stable engine ID, canonical/localized name, system/department owner, purpose, capability and submodule IDs, supported/excluded intents, input/output schema refs, authority scope/prohibited actions, data classification/lawful purpose/retention, provenance requirements, dependencies and contract versions, owner/reviewer, implementation/verification/deployment/runtime statuses, version/supersedes, evidence/test references and last verification time.

Learning, model and rule changes must be evaluated, versioned, tested and human-approved. No automatic production rule/model publication.

## 10. UDE exchange core and production adapter gaps

UDE remains independently owned and currently exposes a Java 17 core plus JSON adapter. The following 14 ports are tracked:

1. AuthorizationPolicyPort
2. ContractRegistry
3. CanonicalizationPort
4. PayloadBytesResolverPort
5. PayloadIntegrityVerificationPort
6. ProvenanceAssessmentPort
7. ProvenanceMetadataResolverPort
8. SchemaValidationPort
9. ExchangeAuditPort
10. AuditCheckpointStore
11. AuditCheckpointSignatureVerifier
12. HandoffGateway
13. HandoffIdempotencyStore
14. QuarantineRepository

Current UDE remediation inventory distinguishes partial/local/interface-only implementations. Missing production-grade areas include secure payload byte resolution, trusted provenance metadata resolution, durable exchange audit/checkpoints, concrete cryptographic verification/key custody, authenticated handoff transport/receipt, durable idempotency and durable quarantine custody. A successful preflight is not dispatch authorization and does not prove a handoff occurred. Hash-chain verification of a supplied segment does not by itself detect tail deletion or full-chain rollback without an independently protected checkpoint.

## 11. Mandatory cross-system contract

Every system exchange must carry:

- contract/schema ID and version;
- authenticated producer and consumer system identities;
- purpose, action class and data classification;
- payload digest and canonicalization profile;
- provenance state and evidence references;
- scoped approval reference where required;
- creation/expiry timestamps and replay/idempotency key;
- trace/correlation ID;
- audit event reference and lifecycle/retention classification.

Invariants:

- no direct cross-system database writes;
- unknown, unverified or unavailable trust state never silently becomes verified or safe;
- sensitive operations fail closed when identity, approval, key, provenance or audit dependencies are unavailable;
- AI, context and intelligence systems cannot directly alter formal VVN01 judgment;
- Guardian cannot rewrite domain judgment or access private keys;
- DESTROYER cannot erase evidence or perform broad destructive shutdown;
- no engine may erase original evidence, counterevidence, provenance, dissent or audit history;
- high-impact, irreversible, financial, legal, medical or external-facing actions require informed human authorization and appropriate dual control;
- no department may expand its own permissions or approve its own release.

## 12. Current source and CI evidence snapshot

Repository: `vvn01cb-hub/vvn01`.

- VVN01 original branch: `recovery/v4.5-evidence-first`.
- VVN01 remediation branch: `work/pds-vvn01-parallel-remediation-2026-12-20`, HEAD `16db22814b084b7d5adc19ca905da2c4e0c24c2a`.
- VVN01 exact-HEAD push CI run `50605225084` completed successfully: Maven tests, Gradle tests, BootJar and Docker build. This is CI evidence for that exact commit only; it is not full integration, security acceptance, deployment or runtime proof.
- UDE original branch: `ude/core-domain-v1.0`.
- UDE remediation branch: `work/pds-ude-parallel-remediation-2026-12-20`, HEAD `325b456a28880549e1fb0c1d517f59c66ac35239`.
- UDE PR CI run `50601475605` completed successfully: Java 17 core install/tests and JSON adapter tests. This does not prove production adapters, durable storage, deployment or end-to-end handoff.
- Both remediation branches are currently unprotected and their latest commits are unsigned/unverified.
- VVN01 and UDE still share one GitHub repository; branch separation is not repository-level isolation.
- Mac test node: Apple M2, 8 GB RAM; Temurin JDK 17 and Docker Engine/hello-world were verified by the user. Project containers/databases have not been created. Local project build/test is not yet evidenced.

## 13. Confirmed gaps and remediation queue

### P0 — safety / decision integrity
1. **V-24:** textual mentions such as “official website/app/announcement” can suppress Unknown or influence counter-evidence without independent source verification. Core policy behavior is not authorized to change yet. Add/approve regression expectations before changing judgment logic.
2. **Routing confidence/unknown gap:** current RoutingEngine routes on risk level only; low risk plus low confidence/unknown coverage can still reach AUTO. Requires explicit policy approval before changing routing rules.
3. **V-26:** unverified evidence can participate in ConfidenceEngine because status/sourceType/independentlyVerified are not enforced in the calculation. Policy decision required before changing weights/eligibility.
4. **DESTROYER:** no verified executable adapter, isolated containment implementation, false-positive drill, independent fallback or recovery acceptance.
5. **CIAPS:** design entry only; no verified implementation or lawful restricted workflow acceptance.

### P1 — identity, ownership, audit and exchange
6. VVN01 case/event records and repository queries do not yet demonstrate user/tenant ownership isolation or object-level authorization; cross-user access tests are missing.
7. Terminal channel/source claims are not independently bound to trusted terminal identity.
8. Same-case sequential idempotency exists, but concurrent duplicate submissions are not proven atomic; case/event/audit transaction atomicity is not proven.
9. Multi-node rate limiting and trusted reverse-proxy source handling are not proven.
10. Docker Compose does not explicitly activate the production Spring profile; security/profile mismatch must be resolved before any deployment.
11. UDE production adapter gaps listed in Section 10 remain open.
12. Audit hash-chain tail deletion/rollback detection requires independently protected signed checkpoints.

### P2 — architecture and operations
13. Independent repositories, branch protections, CI, runtime identities, storage and secret boundaries for independent systems are not yet established.
14. Guardian, Lifecycle, Identity & Approval, Key Vault, Language & Context, Provenance service, independent Audit and Quarantine are architecture targets, not verified deployed systems.
15. Maintenance, Recovery, Monitoring, Incident Response and independent QA need distinct contracts, authority boundaries and test suites.
16. Intelligence Arts Academy historical mission and structure need source recovery; do not invent.
17. CIDS and CIAPS require threat models, lawful scope, restricted data handling and independent acceptance.
18. Cross-platform Windows/Linux/macOS/Android/iOS/Cloud contract and security matrix remains to be run.
19. Instructor, NOD, IRRS, TCGC, Sentinel, Guardian and DESTROYER independence boundaries require adversarial and fault-injection tests.
20. A unified technical manual, user guide, maintenance manual and operations manual remain deliverables.

## 14. Test and acceptance programme

Run in this order, preserving exact commit, command, toolchain, logs, reports and artifacts:

1. Source inventory and original-branch immutable baseline verification.
2. Clean-checkout build and unit tests for VVN01 and UDE separately.
3. VVN01 engine tests: Five Evidence, Three Lens, Scam DNA, fact extraction, counterevidence, unknown, confidence, Risk, Routing, Judge, Result, attack chain, money flow, scam type, keyword, reference check, verification action and CoreOptimization.
4. Decision integrity tests: unverified source, quoted/negated content, speaker attribution, unknown coverage, low-confidence routing, AI adversarial isolation and 165 no-auto-submit.
5. VVN01 persistence/API tests: tenant/case isolation, authz, idempotency under concurrency, transaction atomicity, replay, rate limiting, proxy trust and security headers.
6. UDE contract tests: schema/version compatibility, full RFC 8785 vectors, payload integrity, provenance, authorization, replay/idempotency, audit checkpoint tampering, handoff receipt, quarantine custody and dependency outage.
7. Cross-system contract tests: authenticated identity, scoped approvals, provenance, audit linkage, failure isolation, version mismatch and recovery.
8. Guardian/Sentinel/DESTROYER drills: least-scope containment, false positives, monitor independence, evidence preservation, unaffected-service continuity, fallback and authorized recovery.
9. Maintenance/Recovery/Incident Response/QA separation and repair-validation tests.
10. CI security, dependency, secret scanning, container build and image checks.
11. Cross-platform compatibility and resource-limited Mac test-node validation; serialize heavy builds on the 8 GB Mac.
12. Independent Instructor/IRRS/QA review and human release acceptance.

A test is PASS only when the exact test was actually run and its result/log is recorded. A written test, mock, source review, green CI for a different SHA, or architecture document is not a pass.

## 15. Execution boundaries

Authorized now: read-only audit, remediation planning, edits/tests on the existing VVN01 and UDE remediation branches, and pushes to those branches within the previously granted scope.

Not authorized by this register: merging original branches, production deployment, production data/API/credentials, creating new repositories, creating new independent services/databases, purchasing paid services/hardware, changing branch protection or altering core judgment/risk/routing policy without explicit approval.

Preserve originals. Remediation is additive and traceable. Never delete or overwrite original evidence or baselines.
