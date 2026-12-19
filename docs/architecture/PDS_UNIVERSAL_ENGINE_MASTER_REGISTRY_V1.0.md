# PDS Universal Engine Master Registry V1.0
**Project:** Project Data Scanner / VVN01  
**Status:** Architecture baseline — not implementation evidence  
**Baseline date:** 2026-12-20

## 1. Purpose
This registry is the authoritative capability catalogue consumed by NIRA (Natural Intent Recognition & Activation). Users express needs in natural language; they do not need to know engine names. NIRA interprets and decomposes the request, discovers candidate capabilities, asks each domain engine to independently validate scope, checks authorization and safety constraints, coordinates permitted work, and reports each engine's actual state and result.

A registry entry is not proof that an engine is implemented, tested, verified, or deployed. No engine may be presented as executable unless its implementation and runtime health are independently established.

## 2. Product and architecture boundaries
- PDS is the universal data discovery, recognition, provenance, analysis and integration platform (universal-plus; files and structured/unstructured sources).
- VVN01 remains the specialist anti-scam domain core; PDS must not replace its specialist judgment.
- Integration is modular. Begin as a modular monolith; split deployables only after boundaries and contracts are stable.
- Core VVN01 flow remains: ScamInputController → InputCenter → FiveEvidenceEngine, ThreeLensEngine, Scam DNA Engine, Risk Engine, Routing Engine → JudgeEngine → ResultGenerator → CaseRepository.
- JudgeEngine is an internal system analysis stage, not a court, human reviewer or final legal verdict.
- UDE is the controlled exchange boundary. Original source records and provenance must not be silently overwritten.
- TCGC and human-ethics constraints apply to every system and engine.

## 3. NIRA request lifecycle
1. Receive natural-language request and conversation context.
2. Identify intent, desired outcome, constraints, entities, time sensitivity and ambiguity.
3. Decompose compound requests into atomic tasks.
4. Query the registry by capability and required inputs, not by keyword alone.
5. Send a scoped task proposal to candidate domain engines.
6. Each engine independently returns: in-scope/out-of-scope, required inputs, capability IDs, limitations, authorization needs, dependencies and readiness.
7. NIRA validates permissions, data purpose, provenance, privacy, legal constraints, safety and dependency health.
8. Route only authorized tasks; obtain human approval before consequential or irreversible actions.
9. Monitor actual execution events and reconcile outputs.
10. Present matched engines, role, feature details, status, evidence, uncertainty, blockers and unfulfilled requirements.

NIRA coordinates; it does not override specialist conclusions, grant permissions, approve high-impact actions, modify rules, or command independent departments.

## 4. Required registry record
Every engine record must include:
- engineId (stable, globally unique)
- canonicalName and localizedName
- systemId and departmentId
- purpose and userValue (EUVL)
- capabilityIds and submoduleIds
- supportedIntents and excludedIntents
- inputSchemaRef and outputSchemaRef
- authorityScope and prohibitedActions
- dataClassification, lawfulPurpose and retentionPolicyRef
- provenanceRequirements
- dependencyIds and interfaceContractVersions
- ownerRole and independentReviewRoute
- implementationStatus: PLANNED | REGISTERED_NOT_IMPLEMENTED | IMPLEMENTED
- verificationStatus: NOT_TESTED | TESTED | VERIFIED | FAILED
- deploymentStatus: NOT_DEPLOYED | STAGING | DEPLOYED | SUSPENDED | QUARANTINED | RETIRED
- runtimeHealth: UNKNOWN | HEALTHY | DEGRADED | UNAVAILABLE
- version, schemaVersion, effectiveFrom and supersedes
- evidenceRefs, testRefs, auditPolicyRef and lastVerifiedAt

Never infer one status from another. For example, IMPLEMENTED does not mean VERIFIED, and VERIFIED does not mean DEPLOYED.

## 5. Engine families and initial catalogue

### 5.1 Core platform and coordination
- PDS Core: data intake, normalization, discovery, classification, provenance, analysis orchestration and authorized adapters.
- NIRA: IntentUnderstandingEngine, ContextAnalysisEngine, RequirementDecompositionEngine, EngineCapabilityRegistry, EngineMatchingEngine, CollaborationPlanner, AuthorityPrecheckEngine, ExecutionStateMonitor, UnifiedResponseEngine, UnfulfilledRequirementDetector.
- EDR is retained as registry/descriptor discovery functionality inside NIRA; it is not a user-facing engine-call requirement.
- UDE: CanonicalContract, SchemaValidator, ProvenanceValidator, TrustStateManager, DomainMapper, CompatibilityChecker, HandoffManager, ExchangeAuditLogger.
- SOE: GlobalPerspective, BlindSpotDetection, PredictiveRisk, CrossSystemConflict, ArchitectureIntegrity, RootCauseAnalysis. Read-only observation; no command authority.
- SEB: AuthorityBalance, WorkloadBalance, ResourceBalance, FunctionOverlap, EngineConflict, RiskBalance, DependencyBalance, PriorityBalance, EngineHealthBalance, BalanceReport. Recommends; does not govern departments.
- EUVL: user-value, purpose, input/output, authority, limitations and status transparency standard.

### 5.2 VVN01 anti-scam specialist core
- ScamInputController and InputCenter.
- FiveEvidenceEngine: 事證、源證、理證、心證、反證.
- ThreeLensEngine: logic, criminal psychology and manipulation/behavior-intent analysis; avoid personality diagnosis.
- Scam DNA Engine.
- Risk Engine.
- Routing Engine: AUTO, HUMAN_REVIEW, HUMAN_FIRST.
- JudgeEngine, ResultGenerator, CaseRepository.
- 165 Gateway: may prepare user-authorized reports; no automatic submission.
- Specialist boundaries and evidence-first principles remain intact: keyword is not evidence; signal is not judgment; risk is not verdict; unknown is not safe; dataset is not evidence; AI output is not evidence or verdict.

### 5.3 Independent oversight and governance
- TCGC / GovernanceConstitution, FounderIntentRegistry, ImmutablePolicyRegistry, ConstitutionalVersionRegistry, IntegrityVerification, SignatureVerification, AntiTampering, RecoveryProtection, PolicyEnforcement, AuthorityBoundaryGuard, CrossPlatformGovernanceGuard, ImmutableAuditLedger and GovernanceChangeHistory.
- Human Ethics Governance: EthicalComplianceValidator, HumanRightsProtection, EthicalConflictDetector and ethics audit.
- IRRS: independent review, blind-review support, evidence challenge and review findings. It cannot authorize execution.
- NOD: independent network/security and data/investigation oversight; cannot act as law enforcement or attribute a person without evidence.
- SLO: legal risk review, creator-rights support, contract/licence/privacy review and referral to qualified human counsel; not a court or lawyer substitute.
- Instructor AI: six-stage review only; cannot modify engines, execute/deploy, change its own authority or self-approve.
- IADG: department independence, non-interference, professional boundaries, challenge, dispute and dissent records.
- SADO / human decision owner: one accountable human owner for each consequential decision; dual control/separation of duties where required.

### 5.4 Security, safety and incident response
- Sentinel: AI/tool/input/output/authority-boundary monitoring; cannot disable itself or govern other departments.
- Guardian: protect system, data, accounts, networks and assets within authorized scope.
- DESTROYER: emergency circuit-breaker for substantiated critical authority/governance breaches. Actions are scoped disablement, credential/session revocation, execution isolation and evidence preservation — never destructive deletion. High-confidence imminent threats may be temporarily isolated pending review; permanent retirement and recovery require independent review and authorized human approval.
- PIA: Persona Impersonation & Authentication Defense; identity, role and instruction-origin verification.
- EIPD: Engine Intellectual Property Defense; lawful monitoring of exposed interfaces, asset leakage and public indicators. Similarity alone is not proof of infringement.
- Guardian Hound: package origin, dependency integrity, build provenance, backdoor indicators and supply-chain defense.
- CIDS: phishing/fake-domain, intrusion, malware/ransomware, web/API, network, identity/account, cloud/data and software-supply-chain defense; testing only on authorized systems.
- EIN: lawful external intelligence collection, source verification, cross-source analysis and controlled exchange.
- BIMS: independent forward/reverse evidence mirrors and reconciliation; unresolved contradictions remain unresolved.
- ANPAE / EPDE: public naming-pattern and evasion-pattern analysis with false-association safeguards; similarity does not establish identity.
- Quarantine Vault: preserve fault context, isolate defective components, validate repair and retain auditable history subject to lawful retention limits.
- Maintenance, Recovery, Monitoring, Incident Response and independent QA retain separate duties.

### 5.5 Specialized domain packs
- CIAPS: child-safety and intimate-image abuse protection. Highly restricted handling; no general AI access to suspected illegal imagery, no ordinary model training, metadata/hash-first evidence handling, lawful access and retention controls.
- SLS: senior living and long-term care support, including smartphone assistance, bills/documents, family connection with consent, daily living, scam protection, service navigation, care coordination and accessibility.
- CIDS, CIAPS and SLS are independent domain packs under PDS; they do not become VVN01 submodules.

### 5.6 Learning, quality and operational assurance
- AdaptiveLearningEngine, EvaluationEngine, FeedbackEngine, KnowledgeManagementEngine, RuleVersionEngine, ModelRegistry, AuditEngine, ExplainabilityEngine and LearningGovernanceEngine.
- AIMG: AI model governance, versioning, evaluation, bias/quality monitoring, approval and rollback.
- SRTD: authorized red-team and defense testing in isolated test environments; no unauthorized third-party testing.
- BCDR: business continuity, backup validation, failover and disaster recovery drills.
- DLG: data lifecycle governance, lawful purpose, minimization, retention, anonymization and deletion workflows.
- ZTIA: zero-trust identity and access controls.
- KMS: cryptographic key and secret lifecycle management.
- IAG: integration/API/interface contract governance.
- ADR: appeal, correction, dissent and human reconsideration pathways.
- SRA: operational readiness review before release.
- EAE: external-audit evidence packaging and integrity verification.

## 6. Authority and safety invariants
- No lateral department takeover. Departments may challenge, report and request review within their mandate.
- No AI may expand its own permissions, alter TCGC, approve its own release or conceal audit history.
- NIRA cannot grant access; every task is independently authorized.
- SOE observes; SEB recommends; IRRS reviews; NOD oversees; SLO assesses legal risk; Instructor reviews; Sentinel monitors; Guardian protects; DESTROYER performs scoped emergency isolation.
- DESTROYER must fail safely: no broad destructive shutdown from a single unverified signal; protect audit, backups and unaffected services; use least-scope isolation and a tested independent fallback.
- No engine may erase original evidence, counterevidence, dissent, provenance or audit events.
- Privacy, data minimization, lawful retention and deletion obligations remain binding; append-only audit does not justify indefinite retention of all personal data.
- High-impact, irreversible, financial, legal, medical or external-facing actions require informed human authorization and appropriate dual control.
- External attribution must distinguish technical indicators from verified real-world identity.

## 7. NIRA response contract
For each request, NIRA returns:
- requestId, traceId, intentSummary and decomposedTasks
- matchedEngines[] with engineId, role (PRIMARY | COLLABORATOR | OVERSIGHT), capabilityIds and matchRationale
- each engine's self-assessment and scope decision
- authorizationDecision and any required human approvals
- executionState: NOT_STARTED | READY | RUNNING | BLOCKED | COMPLETED | FAILED | QUARANTINED
- implementation/verification/deployment/runtime statuses
- evidenceRefs, provenance, confidence and unresolved contradictions
- limitations, missing inputs and unfulfilledRequirements[]
- final response with explicit distinction between findings, hypotheses and unknowns

Never display “running” until a real execution event is received. Never display “completed” without a verified completion result. If a registry entry is planned or unavailable, report that transparently and offer a safe alternative.

## 8. Minimum acceptance tests
1. Single-intent matching selects the correct primary engine.
2. Compound request decomposes into independently scoped tasks.
3. Ambiguous request asks one focused clarification.
4. Semantic paraphrases match without relying on literal keywords.
5. Similar engine names do not cause wrong routing.
6. Engine self-assessment can reject out-of-scope tasks.
7. No collaboration path grants extra authority.
8. Unauthorized task is blocked before execution.
9. Planned/unimplemented capability is never shown as running.
10. Unavailable or quarantined engine is not routed.
11. Partial failure is reported per task; successful tasks are not misrepresented.
12. Conflicting evidence and dissent are preserved.
13. DESTROYER only isolates the smallest affected scope and preserves evidence.
14. DESTROYER false-positive and fallback drills pass.
15. TCGC, NOD, IRRS and Instructor independence boundaries are tested.
16. Privacy purpose, retention and deletion controls are enforced.
17. Version mismatch and stale registry entries fail closed.
18. User-facing output shows engine-specific details and truthful execution status.
19. Cross-platform contract compatibility tests pass.
20. Full regression tests protect VVN01 Five Evidence / Three Lens behavior.

## 9. Release gates
- Stage A: registry completeness and ownership review.
- Stage B: API/schema and compatibility review.
- Stage C: security, privacy, legal and authority review.
- Stage D: unit, contract, integration, regression and fault-injection tests.
- Stage E: independent six-stage Instructor AI review plus independent QA.
- Stage F: staging deployment, observability and recovery drill.
- Stage G: human release authorization.
APPROVED is not DEPLOYED. No automatic production rule/model publication.

## 10. Current evidence status
This document records the architecture baseline only. It does not assert that listed engines or modules exist in source code, compile, pass tests, are deployed, or perform live monitoring. Those statuses must be populated from repository inspection, build artifacts, test reports, deployment records and signed runtime evidence.

## 11. Change control
Changes require a versioned proposal, rationale, impact assessment, department review, legal/security/privacy review where applicable, tests, authorized approval and immutable change record. Preserve prior versions and dissent. No silent overwrite of constitutional or historical records.
