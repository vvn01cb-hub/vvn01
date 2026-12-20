# PDS Unified System & Engine Register V1.2.1

**Version:** 1.2.1  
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

Human ethical authority and accountable human approval remain supreme for consequential actions. TECGC is the common governance charter and policy baseline.

PDS is the integration governance and coordination core. It owns the system catalogue, source/version/provenance traceability, dependency graph, integration contracts, cross-system acceptance ledger and gap register. PDS does not replace specialist judgment, own every domain's data, grant permissions, or unilaterally command independent departments.

NIRA is the natural-language intent recognition, task decomposition, capability matching and collaboration coordinator. Its separately testable capabilities are IntentUnderstandingEngine, ContextAnalysisEngine, RequirementDecompositionEngine, EngineCapabilityRegistry, EngineMatchingEngine, CollaborationPlanner, AuthorityPrecheckEngine, ExecutionStateMonitor, UnifiedResponseEngine and UnfulfilledRequirementDetector. EDR (Engine Descriptor/Registry Discovery) remains registry/descriptor discovery functionality inside NIRA, not a separate user-facing engine-call requirement. NIRA cannot grant access, approve high-impact actions, expand its own authority, override a specialist engine, or bypass human approval.

VVN01 remains the independent anti-scam analysis and adjudication product system.

UDE remains the independent data exchange, validation and controlled handoff core. Its core capabilities include CanonicalContract, SchemaValidator, ProvenanceValidator, TrustStateManager, DomainMapper, CompatibilityChecker, HandoffManager and ExchangeAuditLogger. It is the governed cross-system exchange boundary; systems must not write directly into one another's databases.

Independent oversight and control remain separate: NOD oversees, IRRS reviews, SOE observes, SEB recommends, Instructor reviews, Sentinel monitors, Guardian protects, DESTROYER performs narrowly scoped emergency containment, and human owners approve consequential release/recovery. EUVL (Engine User Value Ledger/standard) records each capability's user value, purpose, input/output, authority, limitations and truthful status.

## 3. Integrated system map

```text
HUMAN ETHICS / ACCOUNTABLE HUMAN APPROVAL
                  |
          TECGC GOVERNANCE CHARTER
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

### 3.1 PDS Universal-Plus core module architecture

The user-approved PDS 1.0 baseline is Universal-Plus: Files, Database, API, Code and Cloud sources; Java 17+, Spring Boot, Gradle, PostgreSQL target; Modular Monolith; Adapter + Domain Pack; read-only source discovery/intake by default; Anti-Scam is the first domain pack.

The 16 core modules and package baselines are recorded in [PDS Universal-Plus Core Module Catalog V1.0](PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md):

1. Core — com.pds.core
2. Discovery — com.pds.discovery
3. Connectors — com.pds.connector
4. Ingestion — com.pds.ingestion
5. Parser — com.pds.parser
6. Fingerprint — com.pds.fingerprint
7. Normalizer — com.pds.normalizer
8. Classifier — com.pds.classifier
9. Relationship — com.pds.relationship
10. Conflict — com.pds.conflict
11. Version — com.pds.version
12. Provenance — com.pds.provenance
13. Integration — com.pds.integration
14. Security — com.pds.security
15. Reporting — com.pds.reporting
16. Anti-Scam Domain Pack — com.pds.domain.antiscam

The concrete capability index includes ProjectDiscovery, SourceRegistry, ConnectorManager, ArchiveScanner, IngestionEngine, ContentParser, SchemaDetector, FileFingerprint/SHA-256, DataNormalizer, DataClassifier, RelationshipEngine, ConflictDetector, MissingDataDetector, SourceTraceEngine, VersionEngine, IntegrationEngine and ScanReportEngine. These names are architecture-level capability declarations; implementation is not verified in this branch.

PDS preserves original data and history, does not silently overwrite conflicts, and does not convert discovered content into VVN01 evidence automatically. The standard integration direction is PDS → UDE → VVN01. NIRA may coordinate discovery and task decomposition but cannot authorize high-impact operations or bypass UDE/human approval.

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

### 4.2 VVN01 internal engines and output module

The current service catalogue contains 15 internal specialist/decision engines plus ResultGenerator as a distinct output module. Each retains a separate responsibility and test surface:

1. FiveEvidenceEngine — 事證、源證、理證、心證、反證.
2. ThreeLensEngine — 邏輯、犯罪心理、操控／行為意圖分析；不作人格診斷.
3. ScamDnaEngine — 詐騙結構與攻擊特徵辨識.
4. FactExtractionEngine — 事實、說話者、對象、行動、情境、否定語境擷取.
5. CounterEvidenceEngine — 主動尋找反證及替代解釋.
6. UnknownEngine — 缺失資訊、未驗證資訊與查證缺口.
7. ConfidenceEngine — 證據支持、矛盾、未知覆蓋與信心評估.
8. JudgeEngine — 整合分析結果並產生系統內部判斷.
9. ResultGenerator（output module; not counted as an engine）— 輸出可解釋報告，不得改寫判斷或代替人工決定。
10. AttackChainEngine — 攻擊步驟及控制鏈分析.
11. MoneyFlowEngine — 金流資訊整理；區分陳述、交易紀錄與獨立驗證資料.
12. ScamTypeEngine — 詐騙類型分類.
13. KeywordEngine — 關鍵訊號辨識；關鍵字不是證據.
14. ReferenceCheckEngine — 來源參照及查證狀態檢查.
15. VerificationActionEngine — 查證行動規劃；與 UnknownEngine 協作但保留獨立子責任、介面及測試.
16. CoreOptimizationEngine — 輸入前置檢查、正規化及高價值訊號擷取；已在 VVN01 原始碼中找到 @Service 並由 JudgmentPipeline 呼叫，不得重新設計成不存在的引擎。

**Historical 18-engine count reconciliation:** 15 internal specialist/decision engines + RiskEngine + RoutingEngine + IntegrationIntegrityEngine = 18 named VVN01 engines. ResultGenerator is the report/output module and is not included in that 18-engine count. RiskEngine and RoutingEngine are independent system-level boundaries; IntegrationIntegrityEngine remains a VVN01-local integration adapter/engine pending exact UDE/Audit contract mapping. This reconciles the earlier user-approved 18-engine inventory without dropping ResultGenerator or double-counting modules.

### 4.3 VVN01 orchestration and adapters (not independent domain engines)

- ScamInputController, TerminalController, HealthController: ingress/API controllers.
- InputCenter: application orchestration and idempotency boundary.
- JudgmentPipeline: internal pipeline orchestration.
- TerminalIngressService: terminal input normalization; trusted terminal identity binding remains an acceptance gap.
- SafetyGateway: 165 report preparation; user confirmation required; no automatic submission.
- CargoAiGateway / NoopCargoAiGateway: optional assistive AI adapter; AI output cannot become evidence, risk override or verdict.
- IntegrationLedgerService: VVN01-local application service; does not replace independently governed Audit & Compliance.
- IntegrationIntegrityEngine: one of the historically named 18 VVN01 engines; currently a VVN01-local integration adapter/module pending precise UDE/Audit contract mapping. It is not a separately deployed domain service.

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
12. **UKRD — Universal Knowledge & Reference Database** — independently governed multifunctional reference-data service for verified official URLs/domains, public organization contact channels and phone numbers, merchant/business identity and branch directories, service/app references, source provenance, verification history, freshness and change alerts. It is not the VVN01 case/evidence repository and does not make a source trustworthy merely because a URL or phone number is present.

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
- **腳本藝術學院 / Script Arts Academy:** the canonical, user-corrected independent system. Historical naming sequence: SIES → 腳本情報部 → 腳本藝術學院. Its confirmed mission includes research of news/literature/cases, scam psychology, original logical scripts, scammer-perspective scenario analysis, simulation/validation and knowledge curation. Do not merge it into EIN or CIDS. Detailed historical department layout, source records and service contracts remain NEEDS_SOURCE_RECOVERY.
- **Human Ethics Governance:** EthicalComplianceValidator, HumanRightsProtection, EthicalConflictDetector and ethics audit.
- **TECGC governance components:** GovernanceConstitution, FounderIntentRegistry, ImmutablePolicyRegistry, ConstitutionalVersionRegistry, IntegrityVerification, SignatureVerification, AntiTampering, RecoveryProtection, PolicyEnforcement, AuthorityBoundaryGuard, CrossPlatformGovernanceGuard, ImmutableAuditLedger and GovernanceChangeHistory.

## 8. Specialized domain packs

- **CIAPS:** child-safety and intimate-image abuse protection. Highly restricted handling; no general AI access to suspected illegal imagery, no ordinary model training, metadata/hash-first evidence handling, lawful access, retention and escalation controls. Never ingest or display illegal imagery for general model analysis.
- **SLS:** senior living and long-term care support, including accessibility, daily living, service navigation, care coordination, family connection with consent, document/phone assistance and scam protection.
- **CIDS, CIAPS and SLS** are independent PDS domain packs, not VVN01 submodules.


## 8A. UKRD — Universal Knowledge & Reference Database (multifunctional reference data)

UKRD is a required independent data domain under PDS governance. It expands the project beyond case-only storage into a maintained, searchable, source-traceable reference database. This is a target architecture requirement; no UKRD database instance, schema migration, live connector or refresh worker is claimed to exist until independently verified.

### 8A.1 Data domains

- **Official web references:** official organization websites, verified domains, subdomains, service portals, login/payment pages, public notices and official app-store listings.
- **Public contact references:** published organization/customer-service telephone numbers, hotlines, email addresses, public service hours and official contact channels.
- **Merchant/business directory:** legal/trading name, brand aliases, registration/public identifier where lawfully available, business category, official website, public phone, branch/store addresses, public opening hours, public service channels and status.
- **Public institutions and regulated entities:** government agencies, banks, financial institutions, telecom operators, payment providers, logistics/courier services, utilities, healthcare providers and other public-facing organizations.
- **Digital service references:** apps, package identifiers, publisher identity, official download pages, service endpoints and declared support channels.
- **Threat and correction references:** confirmed impersonation domains/phones, phishing URLs, revoked/changed contact details, correction notices and false-positive/dissent records. A report or allegation must remain labelled as such until independently verified.
- **Reference metadata:** source publisher, source URL, retrieval method, observation time, last verified time, next review due, validity period, verification evidence, reviewer, confidence/status, change history and content digest.

Only public or lawfully licensed business/organization contact data is in scope by default. Private personal phone numbers, private addresses, credentials, OTPs, payment secrets and unrelated personal data must not be collected into the general reference catalogue.

### 8A.2 Trust and verification states

Every record must distinguish at least:
DISCOVERED → SOURCE_IDENTIFIED → FORMAT_VALIDATED → CORROBORATED → HUMAN_OR_POLICY_APPROVED → ACTIVE.

Alternative states:
UNVERIFIED, CONFLICTED, STALE, EXPIRED, REVOKED, SUSPICIOUS, QUARANTINED, REJECTED.

- A URL string, HTTPS lock, search result, caller ID, business listing or user-submitted claim is not proof of official status.
- Prefer the entity's own official publication, regulator/government registers, verified operator channels and authoritative public registries. Record the exact source and the basis for authority.
- Cross-check critical phone/domain changes using an independent authoritative source or an already trusted contact channel; do not verify a suspicious contact by calling the suspicious number itself.
- Separate legal entity, brand, franchise, merchant account, payment recipient, website operator and telephone subscriber; name similarity alone does not establish common ownership.
- Preserve conflicting source records. Never silently overwrite a verified value with a newly discovered value.
- Verification is scoped to a specific entity, field, jurisdiction, purpose and time. A verified website does not automatically verify every subdomain, payment page, phone number or merchant branch.

### 8A.3 Continuous update and freshness policy

“Always updated” is implemented as a measurable continuous-refresh service, not an unsupported promise of instantaneous global accuracy.

- **Event-driven updates:** consume official change feeds, signed notices, regulator publications, approved APIs/webhooks and publisher change notifications where available.
- **Scheduled refresh:** prioritize critical government, banking, telecom, payment and logistics references; use source-specific review intervals and expiry/TTL. Less volatile merchant directory fields can use longer intervals.
- **Change detection:** compare normalized fields and content digests; create a new immutable observation/version for each change; do not overwrite prior snapshots.
- **Urgent invalidation:** allow an authorized source owner or reviewer to flag a domain/phone as revoked, compromised, disputed or unsafe; propagate the status to consuming systems with an auditable event.
- **Staleness monitoring:** calculate next-review deadlines, alert on overdue records, and mark overdue data STALE rather than continuing to display it as currently verified.
- **Refresh outcomes:** store success, failure, source unavailable, rate-limited, parse changed, conflicting sources and manual review required. Failed refresh must never extend a record's verified validity.
- **Service levels:** define refresh cadence and propagation objectives per source class after connector availability, licensing and rate limits are known. Do not claim true real-time updates when the source provides only periodic publication.

### 8A.4 Core logical data model

At minimum, design independently versioned records/tables or equivalent aggregates for:

1. reference_entities — organization, agency, bank, telecom, merchant, service and publisher identity.
2. reference_aliases — names, brands, former names and localized variants.
3. official_domains — registrable domain, subdomain, URL purpose, ownership/authority basis and verification state.
4. official_urls — exact URL, path/purpose, redirect policy, risk flags and source linkage.
5. public_phone_numbers — E.164/local form, extension, purpose, region, publisher and verification state.
6. businesses and merchant_branches — legal/trading identity, category, public contact channels and locations.
7. official_apps — app identifiers, publisher identity, store listing and official download source.
8. source_registry — publisher/source authority, access method, license/terms, reliability and refresh constraints.
9. source_observations — immutable snapshots, retrieval time, response metadata and content digest.
10. field_verifications — field-level verification result, evidence, reviewer, scope and expiry.
11. change_events — old/new value references, detection time, reason and propagation status.
12. refresh_jobs and refresh_runs — schedule, connector, attempt, result, retry and error state.
13. entity_relationships — verified relationships among legal entity, brand, domain, phone, branch and service.
14. disputes_and_corrections — conflict, false positive, correction request and resolution trail.
15. access_audit — who or which system queried, changed, exported or approved a record.

These are logical entities, not a claim that migrations or tables have been created.

### 8A.5 Integration boundaries

- PDS governs catalogue registration, ownership, provenance, version lineage, lifecycle and acceptance.
- UKRD owns the reference-data records and refresh lifecycle.
- UDE exposes versioned, authenticated, purpose-scoped read/exchange contracts; no system writes directly into UKRD storage.
- VVN01 may query official domains, public phones and merchant references as supplementary verification leads. It must preserve the source status, verification time and provenance in its case context; UKRD lookup results are not automatically case evidence or a verdict.
- Guardian/CIDS monitor approved security signals and protect connectors, credentials and data access. They do not silently rewrite reference truth.
- Learning and Simulation systems may use sanitized, licensed snapshots and synthetic cases; they must not poison production reference records.
- External submissions, bulk exports, high-impact updates and connector credential changes require appropriate authorization and audit.

### 8A.6 Security, privacy and operational requirements

- Read-only ingestion by default; field changes are append/version operations with approval rules.
- Least-privilege connector identities, secret vault, TLS, encryption at rest, tenant/project separation where required, rate limits and abuse protection.
- Respect source terms, API quotas, robots/access policies and data licensing; do not bypass access controls.
- Minimize personal data, define lawful purpose and retention, support correction and lawful deletion where required without erasing mandatory audit evidence.
- Backups, restore drills, integrity checks, independent audit checkpoints and disaster recovery.
- Monitor source drift, domain takeover indicators, certificate/ownership changes where lawful, suspicious redirects, phone reassignment reports and stale records.
- No single source or AI extraction may autonomously promote a high-impact domain/phone/merchant record to VERIFIED.

### 8A.7 Acceptance tests

- official vs lookalike domain, Unicode/punycode and deceptive subdomain cases;
- redirects, shortened URLs, login/payment subpaths and domain ownership changes;
- official phone vs spoofed caller ID, reassigned/disconnected number and conflicting public directories;
- legal entity vs brand/franchise/branch/payment recipient distinction;
- stale/expired/revoked data never shown as freshly verified;
- source outage/rate-limit/parser change cannot silently renew trust;
- change history, rollback, duplicate detection and conflict preservation;
- authorization, connector-secret isolation, access audit and export controls;
- update propagation latency measured against each source's declared SLA;
- VVN01 consumes reference data as leads with provenance, not automatic evidence/verdict;
- synthetic/sanitized simulation data cannot contaminate production UKRD records.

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
16. Script Arts Academy detailed historical department structure, source records and service contracts need source recovery; its canonical identity and core mission are confirmed. Do not invent unverified subfunctions.
17. CIDS and CIAPS require threat models, lawful scope, restricted data handling and independent acceptance.
18. Cross-platform Windows/Linux/macOS/Android/iOS/Cloud contract and security matrix remains to be run.
19. Instructor, NOD, IRRS, TECGC, Sentinel, Guardian and DESTROYER independence boundaries require adversarial and fault-injection tests.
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


## Approved system addendum — Performance & Optimization Engine (POE)

**Canonical name:** Performance & Optimization Engine  
**Abbreviation:** POE  
**Requirement status:** APPROVED  
**Implementation status:** NOT_FOUND (architecture definition only)  
**Verification status:** NOT_TESTED  
**Deployment status:** NOT_DEPLOYED  
**Runtime status:** UNKNOWN  
**System boundary:** Independent system-level performance domain under PDS ecosystem governance.

**Purpose:** Measure, diagnose and improve end-to-end ecosystem performance: latency, throughput, queue wait, task completion time, CPU/memory/storage/network utilization, scheduling, bounded parallelism, backpressure, load distribution, cache effectiveness, bottlenecks, capacity forecasting, graceful degradation, benchmark simulation and performance regression.

**Owns:** Performance telemetry contracts, benchmark baselines, workload profiles, performance analysis, capacity forecasts, candidate optimization plans and performance acceptance evidence.

**Collaborates with:** PDS (registry/dependency/acceptance), Monitoring (telemetry), SEB (balance recommendations), Maintenance (separately authorized repairs), Learning & Simulation (isolated candidate testing), BCDR (continuity/failover drills), Independent QA (non-regression acceptance), and system owners through UDE contracts.

**Does not own:** VVN01 evidence or case data, specialist system configuration, identity/keys, security enforcement, audit truth, risk/judgment/routing policy, or production release authority.

**Explicit distinction:** CoreOptimizationEngine remains a VVN01 internal input preflight/normalization/signal-extraction component. POE is an ecosystem-wide performance system. SEB recommends balance; Maintenance performs approved repair. These responsibilities must not be conflated.

**Authority restrictions:** POE is read-only by default. It may generate recommendations and isolated candidate configurations, but cannot self-approve, self-deploy, self-grant permissions, bypass I&A/KMS/UDE/Guardian/audit/provenance gates, disable security/safety controls, erase evidence/audit, or modify Five Evidence/Three Lens/Scam DNA/CounterEvidence/Confidence/Risk/Routing/Judge policies or AUTO eligibility.

**Acceptance requirements:** authenticated and scoped telemetry; reproducible baselines; isolated load/burst/concurrency/queue-saturation/dependency-outage/resource-exhaustion simulations; correctness/security/reliability non-regression; owner approval; independent QA; human approval where consequential; signed release; rollback; safe degradation and auditable change history.

**External resources:** No new external app, paid service, account, device, database, repository or runtime is approved or required for this architecture-recording phase. Later implementation must inventory any proposed resource, purpose, necessity, phase, alternatives, licensing/cost, permission/security risk and availability before use.


## Historical requirement recovery addendum — Maintenance / Script Academy / Intelligence Arts Academy

### Maintenance Engine
- Requirement: REQUESTED / APPROVED as a distinct responsibility domain.
- Implementation: NOT_FOUND / NOT_VERIFIED.
- Verification: NOT_TESTED. Deployment: NOT_DEPLOYED. Runtime: UNKNOWN.
- Confirmed boundary: Maintenance/repair is distinct from Recovery, Monitoring, Incident Response and Independent QA; repair owner cannot self-approve or self-release.
- Automatic fault localization, root-cause analysis, repair-plan generation, security validation, regression testing, rollback, quarantine and independent repair acceptance remain NEEDS_DEFINITION until original Project Data is recovered. Do not present these candidate capabilities as confirmed user requirements.

### 腳本藝術學院
- Canonical requirement: 腳本藝術學院 (user correction: not 情報藝術學院).
- Historical rename sequence: SIES → 腳本情報部 → 腳本藝術學院.
- Requirement: APPROVED as an independent system.
- User-confirmed mission/scope: research news, literature and cases; scam-psychology analysis; original logical script creation; scammer-perspective scenario analysis (including fear/trust conditions); simulation and validation; knowledge curation.
- Implementation: NOT_FOUND / NOT_VERIFIED. Verification: NOT_TESTED. Deployment: NOT_DEPLOYED. Runtime: UNKNOWN.
- It must not be merged into EIN or CIDS, cannot change VVN01 evidence/risk/routing/judgment rules or outcomes, and cannot publish externally without governed approval.
- Research and script outputs retain provenance, source dates, uncertainty, counterexamples, version history and reviewer decisions; they are not automatically evidence or verdicts.
- Any additional capabilities beyond the scope above remain NEEDS_DEFINITION pending source-level recovery.

### 情報藝術學院 — correction of mistaken label
- The user clarified that this is not the intended system name and did not request this system under that label.
- Do not retain it as a separate approved/requested system based solely on the earlier mistaken summary.
- Do not alias it to 腳本藝術學院; the canonical requested system is 腳本藝術學院.


## V-24 source audit evidence — confirmed, remediation blocked

Current source trace confirms that text containing “官方網站/官方App” can suppress the UnknownEngine source-unknown item without independent verification. CounterEvidenceEngine's finding text says self-claimed official status is not independent verification, but its boolean marks that non-empty finding as sufficient; RiskEngine then applies the -8 counter-evidence adjustment. This violates the established “text claim != verified source” invariant.

Status: CONFIRMED IN SOURCE; NOT FIXED; NOT TESTED as a regression; policy approval required before changing core judgment/risk behavior. Acceptance cases are recorded in Ecosystem Integration Blueprint V1.3 Section 18. Do not claim remediation until exact tests pass on the target commit.

## TECGC governance charter — canonical full-text baseline

- Canonical document: `docs/governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md`.
- Version: 1.0.0; requirement status: APPROVED; governance text recorded.
- Scope: all human, service, agent, API, scheduled, automated, administrative, learning/simulation, maintenance/recovery and cross-system actions across PDS, VVN01, UDE and registered independent systems.
- Mandatory controls: authenticated identity and scoped authorization; authenticated encryption in transit; encryption at rest for sensitive stores/backups; AEAD/signatures as appropriate; expiry/replay/idempotency protection; action envelopes and trace IDs; tamper-evident audit with independently protected signed checkpoints; key/certificate/secret lifecycle; provenance, privacy and lawful retention; human approval/separation of duties for consequential actions; fail-closed behavior and independent verification.
- This is a governance requirement, not proof that technical controls are deployed. Ecosystem-wide implementation is PARTIAL; verification NOT_TESTED; deployment NOT_DEPLOYED; runtime UNKNOWN. Each system must maintain article-to-control coverage and evidence.
- Canonical full text is `docs/governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md` V1.0.1, including the Creator-authorized succession safeguards. `TECGC_TERMINAL_ETHICS_GOVERNANCE_CHARTER_V1.0.md` is a non-authoritative summary; `TCGC_GOVERNANCE_CHARTER_V1.0.md` is a preserved historical draft. Do not treat either as a competing authority. Preserve prior references and versions.

## TECGC implementation tracking — action-security coverage matrix

- Initial evidence-bounded matrix: `docs/security/PDS_ACTION_SECURITY_COVERAGE_GAP_MATRIX_V0.1.md`.
- It covers VVN01 APIs, case/database, terminal ingress, internal engines, UDE ports, PDS, UKRD, queues/handoffs, backups, logs/audit, admin/release actions, learning/simulation, CI/CD and independent security/operations systems.
- Matrix statuses are evidence-based; NOT_EVIDENCED does not assert a breach. No ecosystem-wide encryption or traceability compliance is claimed.
- Priorities: VVN01 identity/resource authorization; verified TLS and storage/backup encryption per environment; UDE durable audit/checkpoints/signature/key boundary; replay/idempotency/handoff; secret/key lifecycle; log/backup/admin and per-engine trace coverage.


## 19. TECGC憲章與全系統文件索引（V1.0）

- 最高治理憲章：[TECGC 權威全文 V1.0.1](../governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md)。
- 系統／引擎文件總索引：[PDS System & Engine Documentation Index V1.0.1](../index/PDS_SYSTEM_ENGINE_DOCUMENTATION_INDEX_V1.0.md)。
- 所有登錄系統及引擎均須建立適用的系統總覽、引擎大綱與索引分類、架構／分布圖、服務細項、使用者說明、管理營運手冊、維修手冊、安全隱私手冊、備份復原手冊、API契約、測試驗收與版本修訂紀錄。
- 文件狀態與實作／驗證／部署／執行狀態必須分開記錄；未查證內容不得推定完成。
- 維修須採最小範圍隔離、證據保全、核准修復、獨立驗收及受控恢復，確保主要任務在安全條件下持續或可恢復。
- 憲章級修訂、最高權限與重大跨系統治理決策，僅由經身份驗證的創造者本人核准；人類倫理、基本人權及適用法律仍為不可逾越的最高限制。
- 上述文件建立的是正式治理與文件要求，不代表各引擎手冊、加密設施、權限系統或維修程序已完成實作與驗證。

## 20. Register revision record

| Version | Date | Change |
|---|---|---|
| 1.2.0 | 2026-12-20 | Consolidated PDS/VVN01/UDE architecture and independent system registry |
| 1.2.1 | 2026-12-20 | Added PDS Universal-Plus 16-module architecture, reconciled historical VVN01 18-engine count, corrected Script Arts Academy identity, and aligned canonical TECGC charter reference |

## 21. 使用者輔助配件包（UAP）

UAP（User Assistance Pack）是跨系統使用者體驗與任務輔助層，掛接 PDS 文件索引／來源追溯、NIRA 意圖理解、UDE 受控交換、VVN01 MoneyFlowEngine／五證與未知資訊、UKRD 官方來源參照及 Guardian／TECGC 安全治理。

功能要求：
- 一鍵異常金流線索掃描；
- 一鍵資料整理及欄位校驗；
- 一鍵安全操作優化（僅可逆、低風險、經授權的 UI／流程偏好可自動套用）；
- 白話逐步引導、錯誤預防、進度暫存及恢復；
- 無障礙、多語言預留、螢幕閱讀器、字體縮放、鍵盤操作；
- 結果解釋、可能正常原因、未知資訊、官方查證指引；
- 維修狀態、診斷摘要遮罩及主要任務交接。

UAP 不得自動付款、轉帳、退款、凍結帳戶、報警、向 165 提交、存取銀行憑證或修改 VVN01 核心判斷政策。金流掃描只產生異常線索，不等同詐欺或犯罪認定。不得把使用者上傳的交易資料用於未經授權的跨使用者訓練。

- 架構規格：[UAP V1.0](PDS_USER_ASSISTANCE_PACK_SPEC_V1.0.md)
- 使用者指南：[UAP User Guide V1.0](../manuals/PDS_USER_ASSISTANCE_PACK_USER_GUIDE_V1.0.md)
- Requirement: REQUESTED
- Implementation: NOT_FOUND
- Verification: NOT_TESTED
- Deployment: NOT_DEPLOYED
- Runtime: UNKNOWN

## 22. Register revision record

| Version | Date | Change |
|---|---|---|
| 1.2.2 | 2026-12-20 | Register UAP user assistance layer, one-click money-flow anomaly scan and usability/accessibility functions |

## 23. Language & Context 語言語境資料庫

Language & Context Engine（LCExt）列為 PDS 治理下的獨立語言語境系統，擁有獨立資料責任、語料權利治理、詞彙／句型版本及標註審查流程。它不是 UAP 的內部詞典，也不是 VVN01 裁決引擎。

- 架構規格：[PDS Language & Context Database Architecture V1.0](PDS_LANGUAGE_CONTEXT_DATABASE_ARCHITECTURE_V1.0.md)。
- 核心資料域：Language、Semantic、Context、Negation & Modality、Quotation & Attribution、Speaker & Role、Intent & Speech Act、Tone & Discourse、Cultural & Regional、Temporal、Domain、Provenance & Rights、Annotation & Review、Lexicon & Phrase Governance、Bias & Quality。
- 案件來源語料須記錄來源、取得方式、授權／法律依據、原文雜湊、去識別化、案件範圍、保存期限及審查狀態；來源或權利不明者隔離，不進正式語料。
- 收錄案件來源中的原始用語、俗語、縮寫、諧音、語助詞、語調線索、引用／否定／反問／反諷及角色語境；原文不可被標準化覆蓋。
- 詞彙制定採「原始表達 → 標準詞彙 → 白話解釋 → 受控句型」四層；模型只能提出候選，正式發布須審查與版本化。
- UAP 可使用經審查詞彙與白話句型；VVN01 只接收具來源與限制的語境註記，不得把語境推論轉為證據或裁決。
- Requirement: REQUESTED / APPROVED；Implementation: NOT_FOUND；Verification: NOT_TESTED；Deployment: NOT_DEPLOYED；Runtime: UNKNOWN。

| 版本 | 日期 | 內容 |
|---|---|---|
| 1.2.3 | 2026-12-20 | 登錄獨立 Language & Context 系統、案件語料治理與詞彙／句型治理架構 |
## 24. 統一語言語境、關鍵詞語錄及案件上下文分析（V1.2.4）

Language & Context Engine（LCExt）是所有關鍵詞、關鍵詞語錄、詞組、變體、諧音、縮寫、暗語候選、慣用句及詐騙話術片段的唯一正式詞庫責任系統。Keyword／ScamDna／MoneyFlow／NIRA／UAP 等其他系統只能查詢或提交候選，不得各自發布互不相容的正式詞庫。

LCExt 另須建立 Context Graph／Case Narrative Model，整合說話者、對象、訊息話輪、案件事件、承諾、付款、金流、條件變更、矛盾、反證及未知缺口。分析輸出須回指原始語料或交易紀錄，並附版本、不確定性及替代解釋。

新增 Language Discovery & Update Pipeline：定期搜尋核准來源、比對新舊內容、抽取新詞／變體／語錄、聚類語境、交叉查核來源、建立候選及執行反例回歸。自動化可產生候選與待審清單；正式詞庫發布、高影響語義及風險提示句型變更必須人工審查與版本核准。

完整規格：[PDS Language & Context Database Architecture V1.1](PDS_LANGUAGE_CONTEXT_DATABASE_ARCHITECTURE_V1.1.md)。

狀態：Requirement APPROVED；Implementation NOT_FOUND；Verification NOT_TESTED；Deployment NOT_DEPLOYED；Runtime UNKNOWN。

## 25. 引擎壓力與整合驗證系統（ESIVS）

ESIVS（PDS-ESIVS-001）是獨立品質驗證責任系統，負責引擎清冊完整性、單引擎測試、鏈路測試、全系統測試、重複壓力測試、安全測試、結果證據及缺口分類。它不隸屬於受測引擎，不得自我核准，也不得修改五證、三鏡、Confidence、Risk、Routing 或 Judge 政策。

- VVN01 測試目錄：18 個具名引擎；JudgeEngine 仍標示間接覆蓋，IntegrationIntegrityEngine 的 AnalysisResult overload 尚待直接測試。
- VVN01 ESIVS 測試：26 個必要 Spring 元件檢查、250 次單引擎重複執行、100 次完整 JudgmentPipeline 重複執行、路由邊界檢查。
- 入口：[ESIVS V1.0.1](../testing/ESIVS_ENGINE_STRESS_INTEGRATION_VERIFICATION_SYSTEM_V1.0.md)；單引擎／目錄／鏈路／全量執行器：[verify-engine.sh](../../scripts/verify-engine.sh)。
- VVN01 精確 commit `602a51551e5763b5f123d98f2791d2b611e0116d` 的 CI run `50618350018` 已成功；此證據只涵蓋該 commit 與 CI 環境，不代表生產部署、跨系統或前端驗收。

## 26. PDS 缺失補正代辦與驗收追蹤系統（PRTS）

PRTS（PDS-PRTS-001）是獨立修復工單與依賴追蹤責任系統。它接收 ESIVS 與原始碼盤點所發現的缺失，管理優先級、核准、修正分支、複驗要求及獨立結案證據；不執行測試、不代替專業引擎判斷，也不能自行核准自己的修復。

- 持久化佇列：GitHub Issues，首批七項工作單已建立。
- 執行狀態：Issue-backed queue 已建立；專用 App UI、REST task API、自動 CI 轉工單、自動派工及跨 repository board 尚未實作。
- 規格：[PRTS V1.0](../testing/PDS_REMEDIATION_TASK_SYSTEM_V1.0.md)。

## 27. Register revision record

| Version | Date | Change |
|---|---|---|
| 1.2.5 | 2026-12-20 | Register independent ESIVS verification and PRTS remediation tracking responsibilities with exact-commit acceptance boundary |

## 30. Historical master-registry reconciliation and required additions

**Authoritative cross-check:** `docs/architecture/PDS_UNIVERSAL_ENGINE_MASTER_REGISTRY_V1.0.md` on the preserved `main` branch (blob e18027a7bfef78ee0da9f118866da30dd402643d) lists additional learning, model-governance, red-team, lifecycle, identity, contract-governance, appeal and readiness capabilities. These entries were not all represented explicitly in this consolidated register. They must remain visible; they must not be silently dropped or counted as already implemented.

### 30.1 Additional named engine registrations

The following names are now registered as **architecture-level engine requirements**, pending source recovery and independent implementation verification. The IDs below are provisional stable identifiers for the registry; they do not assert that code exists.

| Proposed engine ID | Canonical name | Responsibility | Boundary / non-duplication rule | Implementation / verification |
|---|---|---|---|---|
| PDS-LEARN-ADAPT-001 | AdaptiveLearningEngine | Governed adaptation of learning content and practice progression | Must not learn from unapproved personal/case data or rewrite specialist decision policies | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-EVAL-001 | EvaluationEngine | Evaluate learning outcomes against versioned rubrics | Evaluation is not case adjudication or release approval | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-FEEDBACK-001 | FeedbackEngine | Collect, classify and route feedback with provenance | Feedback is a proposal, not automatic rule publication | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-KNOW-001 | KnowledgeManagementEngine | Curate versioned knowledge, source links and correction history | Must preserve source provenance and distinguish verified facts from hypotheses | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-RULE-001 | RuleVersionEngine | Version, compare and stage rule changes | Cannot publish high-impact rules without authorized human approval and regression evidence | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-MODEL-001 | ModelRegistry | Register model identity, version, lineage and evaluation artifacts | Registry presence does not mean model approval or deployment | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-AUDIT-001 | AuditEngine | Analyze audit completeness and trace consistency | Does not replace independently protected A&C audit storage/checkpoints | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-EXPLAIN-001 | ExplainabilityEngine | Produce traceable explanations of system outputs and limitations | Must not invent evidence or expose restricted internal data | NOT_FOUND / NOT_TESTED |
| PDS-LEARN-GOV-001 | LearningGovernanceEngine | Govern learning-data eligibility, approval, rollback and retention | Must enforce human review and prevent feedback loops from changing decision policy | NOT_FOUND / NOT_TESTED |
| PDS-AIMG-001 | AIMG | AI model governance, versioning, evaluation, bias/quality monitoring, approval and rollback | Separate from ModelRegistry: AIMG governs lifecycle and approval; ModelRegistry stores model records | NOT_FOUND / NOT_TESTED |
| PDS-SRTD-001 | SRTD | Authorized red-team and defensive scenario testing in isolated environments | Separate from ESIVS: SRTD generates/runs authorized adversarial exercises; ESIVS independently verifies acceptance. No unauthorized third-party testing | NOT_FOUND / NOT_TESTED |
| PDS-ADR-001 | ADR | Appeal, correction, dissent and human reconsideration workflow | Separate from JudgeEngine and IRRS: it manages challenge/correction pathways, not the original judgment or independent review authority | NOT_FOUND / NOT_TESTED |
| PDS-SRA-001 | SRA | Operational readiness review before release | Separate from ESIVS: readiness aggregates test, security, recovery, ownership and operational evidence; it does not replace any test | NOT_FOUND / NOT_TESTED |

### 30.2 Additional independent operational system

| Proposed system ID | Canonical name | Responsibility | Boundary / status |
|---|---|---|---|
| PDS-BCDR-001 | BCDR | Business continuity, backup validation, failover and disaster recovery drills | Independent continuity/recovery system; distinct from Recovery Engine, which executes approved restore/rollback tasks. Architecture requirement only; implementation NOT_FOUND, verification NOT_TESTED, deployment NOT_DEPLOYED, runtime UNKNOWN. |

### 30.3 Existing system responsibilities that require explicit sub-capability registration, not duplicate systems

| Master-registry name | Register under | Required treatment |
|---|---|---|
| DLG | Lifecycle Engine (LCE) | Add data-purpose, minimization, retention, anonymization and deletion-governance capabilities; keep operational lifecycle execution separately permissioned |
| ZTIA | Identity & Approval (I&A) | Add zero-trust identity, continuous authorization and least-privilege capability; do not create a second identity authority |
| KMS | KMS / Secure Vault | Existing responsibility; preserve cryptographic key and secret lifecycle ownership |
| IAG | UDE + PDS Integration Governance | Add versioned API/interface contract governance, compatibility and change-control capability; UDE remains the controlled exchange boundary |
| EAE | Audit & Compliance (A&C) | Add external-audit evidence packaging and integrity-verification capability; do not replace audit custody or independent checkpoints |

### 30.4 Count and acceptance rules

1. These additions are **13 named engine registrations plus 1 independent system registration**. They are not 14 implemented engines/services.
2. DLG, ZTIA, KMS, IAG and EAE are retained as named capabilities under existing system boundaries, not added again as duplicate independent systems.
3. Existing VVN01 count remains 18 by the reconciled definition in section 4.2. ResultGenerator remains a distinct output module, not an engine.
4. PDS's 16 Universal-Plus entries remain core modules; NIRA's 10 entries remain coordination capabilities; UDE's 8 entries remain core capabilities and its 14 Ports remain interfaces. Do not sum these heterogeneous types into one engine count.
5. Before implementation, recover the original source records, assign accountable owners, verify dependencies and contracts, and reconcile any overlap against the source branch. No source code, external service, database, credentials, or deployment is created by this registry update.
6. ESIVS must register and test every engine by exact ID and behavior mapping. A missing source implementation remains REGISTERED_NOT_IMPLEMENTED / NOT_TESTED, never silently omitted or marked passed.
7. SRTD exercises must run only in authorized isolated environments. ADR must preserve dissent and correction history. AIMG and LearningGovernanceEngine cannot self-approve model/rule publication. SRA cannot waive failed or blocked test gates.



## 13. 全域引擎缺口與新增引擎登錄（V1.0 addendum）

本清冊的新增引擎判定與責任邊界，依 [PDS 全域引擎缺口與新增引擎登錄 V1.0](PDS_ENGINE_GAP_AND_NEW_ENGINE_REGISTER_V1.0.md) 執行，並由 [PDS 全系統引擎分布圖 V1.0](PDS_ENGINE_DISTRIBUTION_MAP_V1.0.md) 展示。

本次新增登錄：
- **TACE — Tenant Access Control Engine**（I&A-TACE-001）：租戶、成員、案件所有權與 tenant-scoped authorization；Implementation NOT_FOUND。
- **DPEE — Data Protection & Egress Enforcement Engine**（SEC-DPEE-001）：資料分類、最小化、遮罩及外送政策執行；現有部分元件，完整引擎 NOT_FOUND。
- **TGAE — Transaction Graph & Anomaly Engine**（VVN01-TGAE-001）：正規化交易圖、異常候選與對話交叉比對；Implementation NOT_FOUND。
- **SDLU — Semantic Discovery & Lexicon Update Engine**（LCExt-SDLU-001）：LCExt 子引擎，負責核准來源搜尋、新詞候選、語義漂移與人工審查；Implementation NOT_FOUND。

這四項是新增責任登錄，不代表程式碼已實作、測試、部署或運行，也不改變 VVN01 歷史 18 引擎數。Case Context Graph 與統一詞庫仍歸 LCExt；ESIVS 已是獨立驗證系統；Data Lifecycle、Identity、Key Management、Audit 等既有責任不重複建置。原始 Master Registry 中 AIMG、SRTD、BCDR、DLG、ZTIA、IAG、ADR、SRA、EAE 等名稱保留，須依來源追溯映射到系統／責任域／子引擎，不得因合併清冊而遺失。
