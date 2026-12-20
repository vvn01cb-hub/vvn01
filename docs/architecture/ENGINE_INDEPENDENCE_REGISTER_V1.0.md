# Engine Independence Register V1.0

Status: PROPOSED ARCHITECTURE BASELINE — NOT A DEPLOYMENT OR REPOSITORY MIGRATION
Date: 2026-12-20
Scope: PDS governance, VVN01, UDE, Guardian and supporting platform domains.

## 1. Decision principles

1. A capability becomes an independent system when it owns a distinct trust boundary, data lifecycle, authorization domain, operational SLO, or cross-project responsibility.
2. A computational engine remains an internal VVN01 component when it participates in the same synchronous judgment pipeline and shares the same evidence/decision model. Do not split every class into a microservice.
3. Independent systems own their code, database/storage, CI, runtime identity, secrets, versioning, backup/recovery and acceptance evidence.
4. Cross-system exchange uses versioned contracts (UDE-compatible envelopes), explicit identity/approval, provenance, audit and lifecycle controls. No direct cross-database writes.
5. Guardian can block unsafe operations under approved policy but cannot rewrite VVN01 evidence, risk, confidence or judgment policy, cannot override human final authority, and cannot access private keys.
6. AI output, language/context inference, source claims and risk signals are not evidence or verdicts by themselves.
7. No production migration, live credentials, paid infrastructure or deployment is authorized by this register.

## 2. VVN01 source inventory and placement

### Keep inside VVN01 judgment boundary (not separate deployable systems)

These components are tightly coupled to the shared EvidenceMatrix/JudgmentPipeline and should remain independently testable modules, not separate services at this stage:

- FiveEvidenceEngine
- ThreeLensEngine
- ScamDnaEngine
- FactExtractionEngine
- CounterEvidenceEngine
- UnknownEngine
- ConfidenceEngine
- RiskEngine
- RoutingEngine
- JudgeEngine
- ResultGenerator
- AttackChainEngine
- MoneyFlowEngine
- ScamTypeEngine
- KeywordEngine
- ReferenceCheckEngine
- VerificationActionEngine
- CoreOptimizationEngine

Reason: splitting these now would create synchronous distributed judgment, duplicate evidence state, partial-failure ambiguity and a larger attack surface without an established stable service contract. Their rules and outputs remain separately unit-tested and versioned inside VVN01. Any future extraction requires a separate ADR, data contract, failure policy and independent acceptance.

### VVN01 application orchestration / adapters (not separate engines)

- InputCenter: application orchestration boundary.
- ScamInputController, TerminalController, HealthController: HTTP ingress/controllers.
- TerminalIngressService: terminal normalization/ingress service; terminal-specific identity binding remains a security gap.
- SafetyGateway: safety integration port/gateway; separate only if an external trust boundary is introduced.
- CargoAiGateway / NoopCargoAiGateway: assistive integration adapter; AI remains outside formal judgment.
- IntegrationLedgerService: integration/audit application service; durable independent audit ownership belongs to Audit & Compliance.
- IntegrationIntegrityEngine: retain as VVN01-local adapter/module until its responsibility is specified against UDE and Audit contracts.

## 3. Independent systems to establish

| System | Independence | Owns | Coordination |
|---|---|---|---|
| PDS Governance & Orchestration | Independent control plane | system registry, dependency graph, release/acceptance ledger | coordinates; does not own domain verdicts |
| VVN01 | Independent product system | scam analysis and human-review routing | consumes approved source/context services |
| UDE | Independent exchange system | contracts, preflight, handoff and exchange integrity | sole governed cross-system exchange boundary |
| Guardian Engine (GE) | Independent security oversight system | policy monitoring, deny/hold signals, security posture | can block sensitive operations; no domain judgment override |
| Lifecycle Engine (LCE) | Independent data lifecycle system | registration, version, retention, archive, restore, deletion workflows, custody | governs metadata/workflows, not business verdicts |
| Identity & Approval (I&A) | Independent identity/control system | principals, roles, approvals, revocation, dual control | issues scoped authorization decisions |
| Key Management & Secure Vault (KMS/KV) | Independent cryptographic trust service | non-exportable keys, signing, rotation, revocation, recovery | exposes signing/verification operations, never private key material |
| Language & Context Engine (LCExt) | Independent language/context service | language, negation, quotation, speaker, temporal/domain/cultural context | provides qualified context with provenance; no verdict |
| Provenance & Source Verification (PSV) | Independent trust service | source registry, source identity, signatures, evidence provenance | provides verified/unverified/unknown results to UDE/VVN01 |
| Audit & Compliance (A&C) | Independent evidence/audit service | append-only audit, signed checkpoints, compliance evidence | receives events from every system |
| Quarantine Vault (QV) | Independent isolation/custody service | quarantined code/data/artifacts, chain of custody, release workflow | release requires scoped approval and audit |

## 4. System count and boundary

The target is 11 independent system domains, including VVN01 and UDE. The 18 listed VVN01 computational engines remain internal modules, not 18 extra microservices. The Guardian Engine is a distinct independent system and is not subordinate to VVN01. PDS coordinates all domains but is not an all-powerful judge.

## 5. Mandatory coordination contract

Every system-to-system exchange must carry:
- schema/contract ID and version;
- producer and consumer system identities;
- purpose and action class;
- payload digest and canonicalization profile;
- provenance state and evidence references;
- scoped approval reference where required;
- creation/expiry timestamps and replay/idempotency key;
- trace/correlation ID;
- audit event reference and lifecycle classification.

Required invariants:
- no direct cross-system database writes;
- unknown, unverified or unavailable trust state never silently becomes verified/safe;
- fail closed for sensitive operations when identity, approval, key, provenance or audit dependencies are unavailable;
- no AI/context engine can directly alter formal VVN01 judgment;
- no Guardian policy update without versioned approval and independent tests;
- human ethics and final review authority remain above automated outputs;
- every cross-system contract has compatibility, negative, replay, outage and recovery tests.

## 6. Repository and deployment separation

Target: one repository per independent system, separate CI, branch protections, runtime identity, secrets, storage/database, backups and release process. VVN01 and UDE currently share repository vvn01cb-hub/vvn01; this is not repository-level isolation. No repository creation or migration is recorded by this document. Repository creation capability must be provisioned/authorized before executing the split. Preserve original branches and immutable baselines; migrate by copy/verification, never destructive move.

## 7. Current status and gates

- VVN01 remediation branch CI: latest observed run passed Maven tests, Gradle tests, BootJar and Docker build.
- UDE remediation PR CI: latest observed Java 17 core install and JSON adapter tests passed.
- These are branch CI results only; not production readiness or full system integration.
- Guardian, Lifecycle, Identity & Approval, Key Vault, Language & Context, Provenance service, independent Audit and Quarantine remain architecture targets, not implemented systems.
- Production data, credentials, deployments, paid services and hardware procurement are out of scope absent separate approval.
- V-25 adversarial Cargo AI isolation test is present in JudgmentPipelineTests and included in the latest successful VVN01 branch CI run (11930c3...). It compares all JudgeDecision fields against a Noop baseline for multiple adversarial AI assessments.
- V-24 remains a confirmed source-level defect candidate: textual mentions of an official website/app can suppress an Unknown item, while text-based counter-evidence findings can affect risk/confidence. Core policy changes are not authorized; preserve the issue and obtain an explicit policy decision before changing these rules.
- Next implementation gates: (1) V-24 policy decision and approved regression behavior, (2) repository isolation plan, (3) independent service contracts and threat models, (4) isolated persistence adapters, (5) cross-system contract tests, (6) recovery and operational acceptance.
