# PDS Ecosystem Integration Blueprint V1.3.1

**Version:** 1.3.1  
**Status:** Architecture and integration-contract baseline; not a claim of implementation, deployment, or runtime connectivity.  
**Date:** 2026-12-20  
**Branch:** `work/pds-vvn01-parallel-remediation-2026-12-20`  
**Parent baseline:** PDS Unified System & Engine Register V1.2  
**Purpose:** Define how all requested engines and independent systems form one governed ecosystem while preserving ownership, authority, data, and safety boundaries.

## 1. Non-negotiable architecture

1. Project Data Scanner (PDS) is the integration governance and coordination core: registry, capability catalogue, dependency graph, contract catalogue, provenance, integration planning, acceptance ledger and gap tracking.
2. PDS is not a universal superuser, final judge, owner of every database, or substitute for specialist systems.
3. Human ethical authority and accountable human approval remain supreme for consequential decisions. TECGC defines the common constitutional and policy baseline.
4. NIRA interprets intent, decomposes tasks, discovers capabilities, plans collaboration and monitors execution. It cannot grant authority, approve high-impact actions, override specialist judgment or bypass human approval.
5. Each independent system owns its code, data lifecycle, identity, permissions, secrets, version, CI, runtime, backup/recovery and acceptance.
6. VVN01 remains the anti-scam evidence-analysis and judgment product. Its internal engines remain in one controlled judgment boundary unless an approved extraction decision exists. RiskEngine and RoutingEngine are independent system-level boundaries, with transitional in-repository implementations allowed.
7. UDE is the only standard cross-system data-exchange/handoff boundary. No direct cross-system database writes.
8. Guardian, Sentinel, NOD, IRRS, SOE, SEB, Instructor, DESTROYER, Maintenance, Recovery, Incident Response and Independent QA retain independent duties and cannot self-authorize outside their scopes.
9. Every engine has learning and simulation capability, but learning does not grant permission to self-modify production rules, weights, models, thresholds, routing, authority or external actions.
10. A diagram, interface, test double, document or green CI run is not proof of live connectivity.

## 2. Ecosystem layers

### Layer A — Human and constitutional governance
- Human Ethics Governance / accountable human decision owner / dual approval where required.
- TECGC: Founder Intent, immutable policy/version registry, integrity/signature checks, authority boundaries, anti-tampering, recovery protection and governance history.
- I&A: identity, role, scoped approvals, revocation, separation of duties and approval evidence.
- KMS/KV: key custody, signing, rotation, revocation and recovery; private keys are not stored in ordinary databases.

### Layer B — PDS coordination and registry
- System/engine registry and capability descriptors.
- Source, version, provenance and dependency graph.
- Contract catalogue and compatibility matrix.
- Collaboration plan, task routing and execution-state tracking.
- Integration acceptance, defect/gap register and release evidence.
- PDS can coordinate and block an unaccepted integration, but cannot silently change specialist policy or seize a department's authority.

### Layer C — Intent and workflow coordination
- NIRA: intent understanding, context analysis, requirement decomposition, capability discovery/matching, collaboration planning, authority precheck, execution monitoring, unified response and unfulfilled-requirement detection.
- NIRA issues a proposed workflow plan. Each receiving system independently authenticates the caller, validates scope and decides whether it can accept the request.
- Human approval gates are explicit workflow states, not prompt instructions.

### Layer D — Domain systems
- VVN01: anti-scam analysis and judgment.
- UDE: canonical data contracts, validation, provenance checks, authorization preflight, audit linkage, idempotency and controlled handoff.
- UKRD: verified public reference data for official URLs/domains, published organizational phone/contact channels, merchants/businesses, branches, services/apps, provenance and freshness.
- Guardian/CIDS/Guardian Hound/PIA/EIPD: separate protection and cybersecurity domains.
- CIAPS and SLS: isolated specialist domain packs with distinct data and access rules.
- EIN and 腳本藝術學院 remain separate independent domains; 腳本藝術學院 owns research, scam-psychology analysis, original logical script creation, simulation/validation and knowledge curation. It is not merged into EIN or CIDS.
- Lifecycle, Provenance & Source Verification, Audit & Compliance, Quarantine Vault, Language & Context, Monitoring, Maintenance, Recovery and Incident Response remain separate ownership domains.

### Layer E — Independent oversight and assurance
- NOD: oversight.
- IRRS: independent review and evidence challenge.
- SOE: read-only system-wide observation and blind-spot analysis.
- SEB: balance and dependency recommendations.
- Instructor: six-stage review only.
- Sentinel: boundary and activity monitoring.
- Guardian: authorized protection and containment recommendation/enforcement.
- DESTROYER: narrow emergency circuit-breaker for imminent, substantiated risk; preserves evidence and unaffected services.
- Independent QA: separate acceptance of changes, repairs, recovery and release.

### Layer F — Learning, simulation and quality
- AdaptiveLearningEngine, SimulationEngine, EvaluationEngine, FeedbackEngine, KnowledgeManagementEngine, LearningGovernanceEngine, RuleVersionEngine, ModelRegistry, RegressionEngine, ScenarioLibrary and SimulationOrchestrator.
- AIMG governs model lifecycle, evaluation, bias/quality monitoring, approval and rollback.
- SRTD coordinates authorized adversarial testing in isolated environments.
- BCDR exercises continuity, backups, failover and disaster recovery.
- Each engine has its own learning/simulation profile and data scope; shared services provide reusable infrastructure, not shared authority.

## 3. Ecosystem connection map

```text
                 HUMAN ETHICS / ACCOUNTABLE APPROVAL
                               |
                              TECGC
                               |
                +--------------+--------------+
                |                             |
          I&A / KMS-KV                 Independent Oversight
                |                   NOD / IRRS / SOE / SEB
                |                   Instructor / Sentinel
                |                   Guardian / DESTROYER / QA
                |
       +--------+-----------------------------------------+
       |              PDS GOVERNANCE CORE                 |
       | Registry | Contracts | Provenance | Dependencies |
       | Acceptance | Lifecycle coordination | Audit refs |
       +--------+----------------------+------------------+
                |                      |
              NIRA               Learning & Simulation
       intent / task plan          governed services
                |
       authenticated, scoped requests
                |
       +--------+-----------------------------+
       |                                      |
     VVN01                                   UDE
       |                             canonical exchange boundary
       |                                      |
       |                          +-----------+-----------+
       |                          |           |           |
   UKRD lookup                 Guardian     UKRD       Other systems
   (read-only lead)            / CIDS       services   via contracts
       |
   Evidence provenance retained
       |
   Five Evidence / Three Lens / Scam DNA / Fact & Counterevidence
       |
   Unknown / Reference / Verification / Confidence
       |
   RiskEngine (independent boundary)
       |
   RoutingEngine (independent boundary)
       |
   JudgeEngine -> ResultGenerator -> CaseRepository
       |
   Human review / user action where required

   All domains -> versioned learning records + isolated simulation
   All cross-system exchanges -> identity + purpose + schema + provenance
                               + approval + idempotency + audit + lifecycle
```

The map defines responsibilities and allowed connections. It does not assert that all links currently exist in code or runtime.

## 4. VVN01 internal engine collaboration contract

The VVN01 internal pipeline remains a coordinated analysis graph, not a set of independent microservices:

1. ScamInputController receives a request; InputCenter validates, applies idempotency and orchestrates the case.
2. CoreOptimizationEngine performs preflight, normalization and high-value signal extraction.
3. FactExtractionEngine and Language & Context capabilities identify claims, actors, speaker, target, action, time, negation, quotation and context.
4. KeywordEngine identifies candidate signals only; Keyword != Evidence.
5. ScamDnaEngine and ScamTypeEngine produce structural/type hypotheses, not verdicts.
6. ThreeLensEngine analyses logic, criminal psychology and manipulation/behavior intent without personality diagnosis.
7. FiveEvidenceEngine organizes 事證、源證、理證、心證、反證; CounterEvidenceEngine actively seeks alternative explanations and contradictory evidence.
8. UnknownEngine records missing/unverified information; VerificationActionEngine proposes how to verify those gaps.
9. ReferenceCheckEngine checks provenance and reference status; UKRD can provide public reference leads through UDE. A listed URL/phone/business is not automatically verified evidence.
10. AttackChainEngine and MoneyFlowEngine organize attack/control chains and money-flow claims. Statements, transaction records and independently verified data remain distinct.
11. ConfidenceEngine reports evidence confidence; RiskEngine assesses risk; their responsibilities remain separate.
12. RoutingEngine selects AUTO / HUMAN_REVIEW / HUMAN_FIRST using only an approved, versioned routing policy. Low risk is not equivalent to high confidence or safety.
13. JudgeEngine makes the internal VVN01 decision within its approved remit.
14. ResultGenerator explains the result and next verification steps; it cannot alter the decision or submit a 165 report automatically.
15. CaseRepository persists case output; audit, provenance and lifecycle records remain linked.

Required invariants:
- Keyword != Evidence; Signal != Judgment; Risk != Verdict; Unknown != Safe; Dataset != Evidence; AI output != Evidence/Verdict.
- Preserve original input, source attribution, timestamps, evidence status, counterevidence, unknowns and transformations.
- Unverified evidence must not be silently upgraded or treated as independently corroborated.
- Routing must not infer AUTO eligibility from low risk alone; policy changes require explicit approval and regression acceptance.
- External actions and 165 submission remain user-confirmed.

## 5. Standard system-to-system connection lifecycle

Every connection follows this sequence:

1. **Discover:** PDS/NIRA find the registered capability and owner; unknown systems are not callable by guess.
2. **Describe:** consumer reads purpose, input/output schema, authority, prohibited actions, data class, retention and dependency declaration.
3. **Authenticate:** I&A verifies system and human principals; claimed identity in payload is not trusted identity.
4. **Authorize:** producer and consumer independently check action, purpose, scope, expiry, consent and approval reference.
5. **Prepare:** UDE validates contract/version, canonicalization, schema, payload digest, provenance, expiry and idempotency key.
6. **Preflight:** fail closed on missing identity, approval, provenance, integrity, key or audit dependencies.
7. **Exchange:** UDE performs only the authorized handoff and records an authenticated receipt; uncertain outcomes require reconciliation, not blind retry.
8. **Audit:** append exchange events and independently protected checkpoints; link source, consumer, approval, trace and result.
9. **Accept:** consumer validates semantics and records acceptance/rejection; dispatch success is not business acceptance.
10. **Observe:** PDS and monitoring observe status; they do not rewrite domain truth.
11. **Learn/simulate:** sanitized, licensed or synthetic copies are used in isolated environments; production records remain immutable except governed correction/versioning.
12. **Retire/revoke:** Lifecycle and I&A revoke obsolete contracts, identities and credentials; consumers reject expired/revoked versions.

## 6. Canonical exchange envelope

Each UDE exchange must bind at least:
- message_id, correlation_id, trace_id, idempotency_key;
- producer_system_id, consumer_system_id, authenticated_principal_id;
- contract_id, schema_id, schema_version, canonicalization_profile;
- purpose, action_class, data_classification, jurisdiction and retention_class;
- created_at, expires_at, source_observed_at;
- payload_digest, payload_reference, provenance_state and source_reference_ids;
- approval_id / dual_approval_ids when required;
- lifecycle_state, audit_event_id and signature/key_version references.

No cross-system direct database writes. No system may trust a caller-supplied producer ID without authenticated binding. Duplicate, replay, timeout and uncertain-delivery outcomes must be explicit.

## 7. Learning and simulation is mandatory for every engine

Every engine registry descriptor must declare:
- learning_enabled and supported learning modes;
- simulation_enabled and supported simulation modes;
- allowed training/evaluation data sources and data classification;
- feedback origin, quality and reviewer status;
- baseline version, candidate version, metrics and regression results;
- drift/quality thresholds and stop conditions;
- model/rule/configuration owner and approver;
- rollback target and audit references;
- prohibited self-modification and production publication actions.

Shared capabilities:
- **AdaptiveLearningEngine:** collects approved feedback and patterns; does not decide policy.
- **SimulationEngine / SimulationOrchestrator:** runs reproducible isolated scenarios.
- **ScenarioLibrary:** versioned normal, edge, adversarial, outage and recovery scenarios.
- **EvaluationEngine / RegressionEngine:** compares candidate against baseline and protected holdout sets.
- **FeedbackEngine:** separates verified feedback, unverified claims, disputes and noise.
- **KnowledgeManagementEngine:** stores source-linked, versioned knowledge with expiry and correction.
- **LearningGovernanceEngine / RuleVersionEngine / ModelRegistry / AIMG:** approval, versioning, signing, release and rollback controls.
- **ExplainabilityEngine / AuditEngine:** records why a candidate changed and who approved it.

Required simulation classes for each applicable engine:
- normal, edge, ambiguity, negation/quotation/context;
- adversarial and prompt/instruction-origin manipulation;
- data poisoning, stale source, false association and conflicting source;
- dependency outage, timeout, partial response and version mismatch;
- concurrency, duplicate/replay and resource exhaustion;
- permission escalation, revoked identity and approval expiry;
- component fault, containment false positive and unaffected-service continuity;
- backup/restore, rollback, failover and disaster recovery;
- cross-engine conflict, feedback loop and cascading failure.

Production learning promotion is a gated lifecycle:
`COLLECTED -> QUARANTINED -> QUALITY_CHECKED -> EVALUATED -> REGRESSION_PASSED -> SECURITY_REVIEWED -> HUMAN_APPROVED -> SIGNED_RELEASE -> MONITORED -> ACCEPTED`
Any failed gate remains quarantined or rejected. Rollback must be available. No engine may approve its own candidate, change its own permissions or silently publish a production rule/model.

## 8. Independent systems and domain boundaries

| System/domain | Connects to | Must not do |
|---|---|---|
| PDS | all registered systems through contracts and acceptance | own all data, override specialist verdicts or grant permissions |
| NIRA | PDS registry, capability APIs, workflow status | bypass authz, human gates or specialist authority |
| VVN01 | UDE, UKRD read APIs, approved evidence sources | direct DB writes, treat lookup as evidence, self-submit reports |
| RiskEngine | VVN01 evidence/feature contract | issue final verdict or alter source evidence |
| RoutingEngine | risk, confidence, unknown, policy and governance status | self-expand AUTO scope or replace JudgeEngine |
| UDE | every approved producer/consumer | invent source identity, bypass approval or assume delivery means acceptance |
| UKRD | authoritative public sources, approved connectors, UDE consumers | promote unverified claims to official truth |
| Guardian/CIDS | security telemetry, I&A, audit, scoped enforcement | rewrite VVN01 judgment or access private keys |
| DESTROYER | Guardian/Sentinel/monitoring signals plus independent authorization | destructive deletion or broad shutdown from one unverified signal |
| Maintenance | diagnostics, quarantine, approved repair target, QA | self-approve or self-release repairs |
| Recovery/BCDR | backups, lifecycle, quarantine, human approval | restore untrusted artifacts as trusted |
| Independent QA/IRRS | immutable test evidence, source, candidate and results | execute or approve its own reviewed change |
| CIAPS/SLS | their own restricted domain interfaces | expose restricted data to general AI or other domains without lawful authorization |

## 9. Missing capabilities required before a true ecosystem exists

### P0 — identity, authority and data integrity
- Production I&A with authenticated service identity, human identity, scoped authorization, approval expiry/revocation and dual control.
- KMS/KV with real key custody, signing, rotation and revocation.
- UDE production adapters: secure payload resolver, trusted provenance resolver, durable audit/checkpoints, signature verifier, authenticated handoff/receipt, durable idempotency and quarantine repository.
- Independent audit protection, append-only evidence, signed checkpoints and rollback/tail-deletion detection.
- VVN01 tenant/case/event ownership and object-level authorization; trusted terminal identity binding.
- VVN01 decision integrity: V-24 source-claim verification, V-26 unverified evidence eligibility, low-confidence/unknown-aware routing. Policy decisions must be explicitly approved before code changes.

### P1 — dependable operations and system independence
- Separate repository/runtime/data/identity/secret/CI ownership for independent systems; current same-repository branches do not provide repository-level isolation.
- Atomic case/event/audit transactions, concurrency-safe idempotency, multi-node rate limiting and proxy trust.
- Guardian/DESTROYER executable adapters, least-scope containment, false-positive tests, independent fallback and governed recovery.
- Maintenance, Recovery, Monitoring, Incident Response and QA separate contracts, runbooks, permissions and acceptance.
- UKRD database schema, approved source registry/connectors, refresh scheduler, stale/revoked handling, change review and propagation tests.
- Backup/restore, disaster recovery, observability, alerting, SLOs, capacity and cost controls.

### P2 — quality, scale and complete domain coverage
- Universal engine registry with stable IDs, owners, capability descriptors, version/dependency graph and truthful multi-axis status.
- Complete learning/simulation implementation and per-engine test suites, with isolated data, model/rule governance and reproducibility.
- Language/context engine robust enough for speaker, quotation, negation, temporal context and multilingual/domain context; current simple keyword/text matching is insufficient for high-confidence conclusions.
- Cross-platform acceptance for Windows, Linux, macOS, Android, iOS and cloud.
- Intelligence Arts Academy historical definition recovery; CIDS/CIAPS/SLS domain-specific threat, privacy and lawful-operation acceptance.
- Unified technical, operator, security, maintenance, recovery and user manuals.
- Independent external review and measurable production readiness.

## 10. Acceptance gates for ecosystem status

The ecosystem may only be called **integrated** when all applicable gates pass on recorded exact versions:

1. Every requested system appears in the registry with Requirement / Implementation / Verification / Deployment / Runtime statuses.
2. Every system has a named owner, stable ID, purpose, authority, prohibited actions, data classification and lifecycle.
3. Every connection has versioned schema, authenticated identities, scoped authorization, provenance, audit, idempotency and failure policy.
4. UDE integration tests pass across real adapters, including duplicate, timeout, replay, outage, version mismatch and uncertain delivery.
5. VVN01 tests cover all engines, evidence status, source authenticity, context, counterevidence, unknown, confidence, routing and human escalation.
6. Cross-user/tenant isolation, concurrency, transaction atomicity, secret handling and security tests pass.
7. Learning/simulation tests prove reproducibility, data isolation, regression, no self-approval and rollback.
8. Guardian/DESTROYER drills prove narrow containment, evidence preservation, false-positive recovery and unaffected-service continuity.
9. Backup/restore and disaster-recovery drills pass.
10. Independent QA/IRRS review and accountable human acceptance are recorded.
11. Staging runtime health, monitoring, SLO and incident response are demonstrated before production release.
12. Production deployment requires separate explicit authorization; this blueprint does not grant it.

## 11. Current evidence-based status

At the time this blueprint is authored:
- VVN01 has a real Java/Spring Boot source tree with internal engine classes and a JudgmentPipeline; CoreOptimizationEngine is a Spring service called by the pipeline.
- RiskEngine and RoutingEngine are approved independent system boundaries in architecture, but not yet extracted into independent repositories/services.
- UDE has a Java 17 core and JSON adapter; its production adapter gaps are recorded in the UDE port matrix.
- UKRD exists as an architecture/data-domain requirement in V1.2; no database migration, live connector or refresh worker is verified.
- The independent system catalogue is largely architecture/design-level; most independent domains do not have verified independent code, storage, identity or runtime.
- Learning/simulation capabilities are specified as mandatory shared and per-engine capabilities; implementation across all engines is not verified.
- Previous CI successes apply only to their exact historical commits. The current V1.2 HEAD has no recorded workflow run in the evidence snapshot; this new document must be checked independently.
- The Mac test node has JDK 17 and Docker Engine verified, but project containers/databases and local project integration tests have not been run.

## 12. Execution and change boundaries

Authorized within the existing remediation scope: source inventory, architecture documentation, tests and remediation changes on existing VVN01/UDE remediation branches, and pushes to those branches.

Not authorized by this document: merging original branches, production deployment, production data/APIs/credentials, new repositories, new independent services/databases, paid resources, branch-protection changes or unapproved changes to core judgment/risk/routing policy.

Preserve original branches and evidence. This blueprint is a contract target; implementation must proceed incrementally, with independent ownership and acceptance.

## 16. Approved independent system: Performance & Optimization Engine (POE)

**Requirement:** APPROVED  
**Implementation:** NOT_FOUND (architecture definition only)  
**Verification:** NOT_TESTED  
**Deployment:** NOT_DEPLOYED  
**Runtime:** UNKNOWN  
**Ownership:** Independent system-level performance domain; coordinated by PDS, not owned as a VVN01 judgment sub-engine.

### 16.1 Purpose and responsibility
POE is responsible for measurable end-to-end performance of the governed ecosystem, including:
- request latency (p50/p95/p99), throughput, queue wait and task completion time;
- CPU, memory, storage I/O, network and connection-pool utilization;
- workload scheduling, bounded parallelism, backpressure, queue prioritization and load distribution;
- cache effectiveness, resource contention and bottleneck diagnosis;
- capacity forecasting, cost/performance trade-offs and graceful degradation recommendations;
- reproducible performance simulation, benchmark comparison, regression detection and rollback recommendations.

POE observes and optimizes execution efficiency. It does not determine whether evidence is true, whether a scam occurred, or whether a case may be routed to AUTO.

### 16.2 Separation from existing engines
- **CoreOptimizationEngine (VVN01 internal):** input preflight, normalization and signal extraction within the VVN01 analysis pipeline.
- **POE (independent):** ecosystem-wide runtime performance measurement and optimization.
- **SEB:** analyzes system/authority/workload/resource balance and recommends balance changes; it is not the performance executor.
- **Maintenance:** performs separately authorized repair and upkeep; POE does not repair components itself.

The existing CoreOptimizationEngine must not be renamed, replaced or expanded into POE without a separate approved change.

### 16.3 Allowed interfaces and collaboration
- Read telemetry and resource metrics through authenticated, purpose-scoped, versioned contracts.
- Publish performance findings, benchmark reports, capacity forecasts and proposed optimization plans to PDS.
- Coordinate with Monitoring, SEB, Maintenance, Learning/Simulation, BCDR and Independent QA through UDE contracts.
- Submit candidate configuration/scheduling/cache changes for isolated simulation and independent evaluation.
- Require owner-system acceptance and human approval for consequential or cross-system changes.

### 16.4 Prohibited authority
POE must not:
- change Five Evidence, Three Lens, Scam DNA, counterevidence, confidence, risk, routing or JudgeEngine policy;
- increase AUTO eligibility, lower human-review thresholds or change decision outcomes;
- bypass I&A, KMS/KV, UDE, Guardian, audit, provenance or approval gates;
- erase, rewrite, suppress or downgrade evidence, audit records, unknowns or dissent;
- self-grant permissions, self-approve candidates, deploy changes or modify another system's production configuration;
- optimize by disabling required security, integrity, privacy, safety or recovery controls.

### 16.5 Acceptance gates
1. Baseline metrics and workload profiles are versioned and reproducible.
2. Telemetry is authenticated, scoped, minimized and protected against spoofing.
3. Load, burst, concurrency, queue saturation, dependency outage and resource-exhaustion simulations are isolated.
4. Performance gains are measured against a fixed baseline and include correctness, security and reliability non-regression.
5. Every candidate has owner approval, independent QA evidence, human approval where required, signed versioning and rollback target.
6. Optimization failure degrades safely and preserves audit/evidence and unaffected services.
7. No POE action can alter VVN01 judgment or routing semantics.

POE remains an approved requirement only. This section does not authorize creation of a new repository, service, database, cloud resource or production deployment.


## 17. Historical requirement recovery — Maintenance and Academy identity

This section separates user-confirmed historical constraints from details that remain provisional or unrecovered.

### 17.1 Maintenance Engine
**Requirement:** REQUESTED / APPROVED as an independent responsibility domain  
**Implementation:** NOT_FOUND / NOT_VERIFIED  
**Verification:** NOT_TESTED  
**Deployment:** NOT_DEPLOYED  
**Runtime:** UNKNOWN

Recovered scope currently supported by prior project discussion:
- Maintenance, Recovery, Monitoring, Incident Response and Independent QA must retain distinct responsibilities.
- Maintenance has been described at a high level as maintenance/repair; it must not self-approve repairs or self-release a repaired component.
- Automatic fault localization, root-cause analysis, repair-plan generation, security validation, regression testing, rollback execution, failed-component quarantine and independent repair acceptance are **not yet confirmed as the user's original Maintenance specification**. They remain candidate capabilities pending recovery of the original Project Data.
- Recovery, Monitoring, Incident Response and Independent QA must not be silently absorbed into Maintenance.

### 17.2 腳本藝術學院 — recovered user-approved identity and scope
**Canonical name:** 腳本藝術學院  
**Historical rename sequence:** SIES → 腳本情報部 → 腳本藝術學院.  
**Requirement:** APPROVED / user-confirmed independent system.  
**Implementation:** NOT_FOUND / NOT_VERIFIED.  
**Verification:** NOT_TESTED. **Deployment:** NOT_DEPLOYED. **Runtime:** UNKNOWN.

**Confirmed mission and scope:** research news, literature and cases; study scam psychology and manipulation patterns; create original, logically structured scripts; analyze scenarios from the scammer's perspective (including fear and trust conditions) without endorsing or operationally enabling wrongdoing; simulate and validate script logic, consistency and safety; and curate source-linked knowledge.

**Ownership and boundaries:**
- Independent research, analysis, script-development, simulation/validation and knowledge-curation system under PDS registry/governance.
- Not a submodule of EIN or CIDS, and must not be merged into either.
- It may provide source-linked research, hypotheses, scripts and simulation findings to authorized consumers through governed contracts; these outputs are not automatically evidence, verified facts or VVN01 verdicts.
- It cannot alter Five Evidence, Three Lens, Risk, Routing or JudgeEngine rules/outcomes, grant itself authority, or publish externally without applicable human and system-owner approval.
- Preserve provenance, source dates, uncertainty, counterexamples, version history and reviewer decisions.

**Identity correction:** The user clarified that the intended system is 腳本藝術學院, not 情報藝術學院. Do not treat 情報藝術學院 as an independently requested system based on the earlier mistaken label. Do not assume the two names are identical or aliases; the available correction only establishes the canonical requested system as 腳本藝術學院.

**Acronym:** SICA was assistant-proposed and is not a user-confirmed canonical acronym; do not use it as the system ID without approval.


## 18. V-24 source-level confirmation (no policy change applied)

**Finding:** CONFIRMED IN SOURCE on the current VVN01 remediation branch. **Remediation:** BLOCKED pending explicit judgment-policy approval; this record does not change core behavior.

Source trace:
- `UnknownEngine.analyze(text, core)` omits the unknown item “真實官方來源尚未確認” whenever the input text contains “官方網站”, “官方App” or “官方 APP”. This is text-presence logic, not independent source verification.
- `CounterEvidenceEngine.analyze(text)` adds a finding that a self-claimed official channel is not independent verification. However, for that non-empty finding, `insufficientIndependentCounterEvidence` is false because the current boolean is true only for the single default “目前沒有…” finding.
- `RiskEngine.calculate(..., counter, ...)` subtracts 8 when `insufficientIndependentCounterEvidence` is false.
- Therefore a message merely mentioning an official website/app can remove an unknown-source item and may enable the counter-evidence risk reduction despite the finding text explicitly saying it is not independently verified.

Required acceptance cases before remediation:
1. “請至官方網站自行查證” with no independently authenticated source must remain unverified and must not create sufficient independent counter-evidence.
2. Quoted, negated, hypothetical and third-party speaker mentions of official channels must not upgrade source status.
3. Only a trusted verifier result bound to the exact entity/domain/path, purpose and observation time may change source verification state.
4. Verifier outage, timeout, stale source or conflicting authoritative records must fail closed and preserve the unknown.
5. Risk score must not receive the counter-evidence reduction from a text-only claim.

**Approval gate:** Do not alter Confidence/Risk/Routing/Judge semantics, weights or thresholds until the user explicitly approves the exact policy decision and regression expectations. Keep this defect visible and do not label it fixed.


## 19. PDS Universal-Plus core module baseline

PDS retains the user-approved Universal-Plus baseline: Files / Database / API / Code / Cloud source coverage; Java 17+, Spring Boot, Gradle, PostgreSQL target; Modular Monolith; Adapter + Domain Pack; read-only source discovery and intake by default; Anti-Scam as the first domain pack.

The 16 modules and package baselines are defined in [PDS Universal-Plus Core Module Catalog V1.0](PDS_UNIVERSAL_PLUS_CORE_MODULE_CATALOG_V1.0.md): Core, Discovery, Connectors, Ingestion, Parser, Fingerprint, Normalizer, Classifier, Relationship, Conflict, Version, Provenance, Integration, Security, Reporting and Anti-Scam Domain Pack.

Canonical flow: ProjectDiscovery → SourceRegistry → ConnectorManager → IngestionEngine → ContentParser / SchemaDetector → FileFingerprint (SHA-256) → DataNormalizer → classification / relationship / conflict / missing-data / version / provenance analysis → IntegrationEngine → UDE contract and authorization gate → VVN01 domain adapter → human-governed decision and reporting.

Original data, source provenance, conflicts and version history must be preserved. PDS discovery or AI analysis is not itself verified evidence. PDS does not bypass UDE, VVN01 specialist policy or human approval. These modules are architecture requirements; no PDS Java implementation or runtime is claimed by this document.

## 20. Blueprint revision record

| Version | Date | Change |
|---|---|---|
| 1.3.0 | 2026-12-20 | Ecosystem integration blueprint baseline |
| 1.3.1 | 2026-12-20 | Added PDS Universal-Plus core modules, explicit PDS → UDE → VVN01 flow and clarified NIRA authority boundary |
