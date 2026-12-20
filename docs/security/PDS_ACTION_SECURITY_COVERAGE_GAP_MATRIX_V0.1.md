# PDS Ecosystem Action-Security Coverage & Gap Matrix V0.1

- Date: 2026-12-20
- Branch: `work/pds-vvn01-parallel-remediation-2026-12-20`
- Purpose: first evidence-bounded coverage register implementing TECGC V1.0 Articles 4–14.
- Status: INITIAL INVENTORY — NOT A SECURITY CERTIFICATION.
- Rule: NOT_EVIDENCED means the inspected source/configuration does not prove the control; it does not prove a live breach or prove the control is absent in every deployment.

## 1. Coverage status vocabulary

| Status | Meaning |
|---|---|
| VERIFIED_IN_SOURCE | Exact source/configuration demonstrates the control; runtime behavior still may require tests |
| PARTIAL | Some control exists but scope/guarantee is incomplete |
| INTERFACE_ONLY | Port/contract exists without production-capable adapter |
| NOT_EVIDENCED | No sufficient source/config/runtime evidence found |
| NOT_APPLICABLE | Justified with documented rationale |
| NOT_TESTED | Required acceptance test has not been run |
| UNKNOWN | Deployment/runtime state is not established |

## 2. Initial system coverage

| System / surface | Identity & authorization | Transit encryption | At-rest encryption | Integrity / signature | Replay / idempotency | Audit / traceability | Key lifecycle | Status / evidence |
|---|---|---|---|---|---|---|---|---|
| VVN01 REST APIs | PARTIAL — `/api/**` authenticated by HTTP Basic; no demonstrated resource/tenant ownership | NOT_EVIDENCED — source config does not prove deployed TLS termination | NOT_EVIDENCED | PARTIAL — local audit/integrity components exist; end-to-end signature assurance not proven | PARTIAL — sequential case handling exists; concurrent atomicity not proven | PARTIAL — local integration ledger/audit paths exist; independent tamper-evident checkpoints not proven | NOT_EVIDENCED | P0 identity/ownership gap recorded; no production runtime evidence |
| VVN01 case repository / DB | NOT_EVIDENCED — repository operations keyed by caseId without principal/tenant scope | NOT_EVIDENCED | NOT_EVIDENCED — H2/Postgres config does not establish encryption at rest | PARTIAL — audit model exists; tamper/rollback protection not proven | PARTIAL — concurrent idempotency/transaction atomicity not proven | PARTIAL — DB audit/event records exist; independent signed checkpoint absent from evidence | NOT_EVIDENCED | Migrations V1–V3 lack owner/tenant relationships |
| VVN01 terminal ingress | PARTIAL — channel is supplied by request path; trusted terminal identity binding not proven | NOT_EVIDENCED | NOT_APPLICABLE for transient ingress only; downstream persistence covered separately | NOT_EVIDENCED — caller-claimed channel not independently bound | PARTIAL / NOT_TESTED | PARTIAL — integration ledger | NOT_EVIDENCED | Terminal identity/source binding gap |
| VVN01 internal engines (Five Evidence, Three Lens, Scam DNA, Risk, Routing, Judge, Result, others) | INHERITS application boundary; engine-specific authorization not evidenced | NOT_APPLICABLE for in-process calls; external boundaries must be assessed | NOT_APPLICABLE as code modules; any persisted state covered by repository/DB row | NOT_EVIDENCED — no universal signed action envelope demonstrated | NOT_EVIDENCED — engine invocation replay semantics not comprehensively evidenced | PARTIAL — pipeline and integration events; complete action trace not proven | NOT_EVIDENCED | Per-engine coverage still requires source-path inventory |
| UDE core ports | INTERFACE_ONLY / PARTIAL — deny-all authorization adapter exists; full production identity lifecycle not proven | INTERFACE_ONLY — HandoffGateway has no production transport adapter | INTERFACE_ONLY — durable stores absent | PARTIAL — canonicalization/payload integrity components exist; production signature/key custody incomplete | INTERFACE_ONLY — idempotency orchestration exists, durable atomic store absent | INTERFACE_ONLY — audit/checkpoint ports lack production-grade durable implementations | NOT_EVIDENCED — KMS/HSM integration absent | UDE P0 durable-adapter plan records exact gaps |
| PDS governance / registry | Requirement-level governance only; enforcement identity not evidenced | NOT_EVIDENCED | NOT_EVIDENCED | PARTIAL — Git commit history gives version trace, not signed runtime audit | NOT_APPLICABLE to static documents; registry update workflow needs authorization controls | PARTIAL — versioned source history, no ecosystem immutable audit service proven | NOT_EVIDENCED | Charter and architecture documents are governance requirements, not runtime enforcement |
| UKRD reference data | NOT_IMPLEMENTED | NOT_IMPLEMENTED | NOT_IMPLEMENTED | Requirement includes provenance/digests; no live store evidence | NOT_IMPLEMENTED | Requirement includes observations/change history; no running audit evidence | NOT_IMPLEMENTED | No database/schema/connector/refresh worker verified |
| Queues / event bus / async handoffs | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | UDE contract requirement only | UDE idempotency interface only | End-to-end event trace not evidenced | NOT_EVIDENCED | No production message broker/transport established |
| Backups / snapshots / restore | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | Restore integrity/checkpoint not evidenced | NOT_APPLICABLE | Restore audit not evidenced | NOT_EVIDENCED | No production backup system or restore drill established |
| Logs / audit / security events | PARTIAL — application authentication exists | NOT_EVIDENCED | NOT_EVIDENCED | PARTIAL — hash-chain design exists in UDE; independent signed checkpoint store not implemented | NOT_EVIDENCED | PARTIAL — event/ledger source exists; tamper/rollback protection incomplete | NOT_EVIDENCED | Log redaction, retention, independent checkpoint and rollback tests outstanding |
| Admin / configuration / release actions | PARTIAL — repository access is external; app-level separation not evidenced | GitHub transport security is provider-managed; local action coverage not proven | NOT_EVIDENCED for exported artifacts/secrets | PARTIAL — Git commit history; signing/verified provenance not established | NOT_EVIDENCED | PARTIAL — commit history only; no unified approval/action envelope | NOT_EVIDENCED | Remediation branch unprotected and commits unsigned/unverified in last recorded check |
| Learning / simulation / model and rule changes | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | Requirement calls for versioning and approval; runtime signatures not evidenced | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | No production learning pipeline/control evidence |
| CI/CD / build artifacts / dependencies | GitHub access controls not equivalent to project runtime IAM | Provider-managed transport; project deployment transport unknown | Artifact/repository encryption provider-managed, not independently evidenced here | PARTIAL — commit SHA and CI run evidence; artifact signing/attestation not evidenced | NOT_APPLICABLE | PARTIAL — CI run logs exist for exact commits | NOT_EVIDENCED | Secret scanning, SBOM, artifact signing, provenance and protected approvals need verification |
| Guardian / Sentinel / DESTROYER / Maintenance / Recovery | Architecture requirements only | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | NOT_EVIDENCED | No verified enforcement services or runtime evidence |

## 3. Confirmed source evidence and known gaps

### VVN01
- API security source: `ApiSecurityConfig` authenticates `/api/**`, uses stateless HTTP Basic; `.anyRequest().permitAll()` means non-API routes are not globally authenticated by that rule.
- Production properties use environment-provided single API username/password; this is not evidence of a multi-user/tenant identity and lifecycle system.
- `CaseRepository.findById(caseId)` / `save(caseId,result)` and JDBC implementations are case-ID scoped without authenticated principal/tenant ownership.
- `IntegrationLedgerService.findByCaseId` and JDBC event lookups are likewise case-ID scoped.
- Migrations V1–V3 do not establish tenant/owner columns and relationships.
- `RateLimitFilter` is process-local; multi-node enforcement is not established.
- `application-prod.properties` and Compose profile activation require separate review; TLS termination and database encryption cannot be inferred from application source.
- Security headers exist, but headers do not substitute for identity, authorization, encryption or audit integrity.

### UDE
- Domain ports exist for audit, checkpoints, signature verification, handoff, idempotency and quarantine, but durable production adapters are missing.
- Hash-chain verification of a supplied segment alone cannot detect deleted tail or full-chain rollback without an independently protected signed checkpoint.
- Handoff idempotency orchestration does not prove durable atomic uniqueness across concurrent workers/restarts.
- No KMS/HSM, database persistence adapter or production handoff transport is evidenced.

### PDS / UKRD / independent systems
- PDS governance records define requirements and boundaries; they do not prove running enforcement.
- UKRD has a logical data model and governance requirements, but no verified database instance, schema migration, connectors or refresh workers.
- Guardian, Sentinel, DESTROYER, Maintenance, Recovery and independent Audit/Key systems remain requirements/architecture entries unless source/runtime evidence proves otherwise.

## 4. Priority remediation sequence

1. **P0-A — Identity and resource ownership:** bind authenticated principals/tenant membership to case, event, attachment, export and audit access; deny cross-scope access; add integration tests. Do not guess ownership for legacy records.
2. **P0-B — Cryptographic boundary inventory:** identify actual TLS termination, certificate trust, DB/storage encryption, backup encryption and any field-level encryption per deployed environment. No claim of encryption until configuration and runtime evidence are verified.
3. **P0-C — UDE durable audit/checkpoint/key contracts:** implement persistent append-only audit, independently protected signed checkpoints and signature verification via an approved key boundary.
4. **P0-D — Replay/idempotency/handoff:** atomic durable idempotency claim, authenticated audience-bound handoff, signed receipts, retry reconciliation and failure injection.
5. **P0-E — Secret/key lifecycle:** secret scanning, secret redaction, separate environments, rotation/revocation/recovery and access audit.
6. **P1 — Logs, backups and administrative actions:** protected storage, retention/deletion, restore verification, approval envelope and independent audit.
7. **P1 — Per-engine invocation trace:** actor, engine/version, input digest, purpose, policy, authorization, start/end, outcome and linked evidence; redact sensitive payloads.
8. **P2 — Independent systems and UKRD:** do not instantiate new resources until separate resource approval, threat model, data classification and operational owner are approved.

## 5. Acceptance gate

A row may move to VERIFIED only when all of the following are linked:
- exact source/configuration path and commit;
- deployment-specific configuration evidence (secrets redacted);
- reproducible tests and actual passing result;
- negative/failure-injection tests;
- independent review where required;
- deployment and runtime evidence for the exact environment.

A passing unit test or CI run does not prove production encryption. A TLS configuration file does not prove the deployed endpoint negotiates secure TLS. A database product's encryption feature does not prove it is enabled for the actual instance.

## 6. Explicit non-actions

This matrix does not create databases, queues, KMS/HSM, certificates, accounts, services, cloud resources or production connections. It does not authorize production migrations, deployment, or changes to VVN01 evidence/risk/confidence/routing/judgment policy.
