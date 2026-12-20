# PDS Whole-Ecosystem Encryption & Traceability Coverage Matrix V1.0

**Governance authority:** TECGC V1.0.1 — docs/governance/TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md  
**Scope:** PDS, VVN01, UDE, UKRD and every registered independent system/engine.  
**Status:** Source-backed gap inventory and acceptance plan; not proof of cryptographic or runtime coverage.  
**Baseline:** 2026-12-20  
**Change boundary:** Existing VVN01/UDE remediation branches only. No production data, new database/service/account, KMS/HSM, certificates, external endpoint or deployment created.

## 1. Governing rule

Apply TECGC Articles 1–17. Every action must have the appropriate combination of authenticated identity, authorization, confidentiality, integrity/origin authentication, replay/idempotency protection, traceable audit, key lifecycle and human approval. Do not label a component encrypted or traceable without exact source, test, CI and runtime evidence.

Statuses:
- Requirement: APPROVED / NEEDS_DEFINITION
- Implementation: NOT_FOUND / INTERFACE_ONLY / PARTIAL / IMPLEMENTED
- Verification: NOT_TESTED / TESTED / VERIFIED / FAILED
- Deployment: NOT_DEPLOYED / STAGING / DEPLOYED / SUSPENDED / QUARANTINED
- Runtime: UNKNOWN / HEALTHY / DEGRADED / UNAVAILABLE

UNKNOWN is not VERIFIED; a source declaration or successful compile is not runtime proof.

## 2. Coverage matrix

| Surface / action class | Required safeguards | Current source-backed position | Priority / acceptance evidence |
|---|---|---|---|
| Creator identity and constitutional approval | Independently verified Creator principal; protected signing key; exact-version approval; recovery | TECGC requirement documented; Creator identity binding and cryptographic approval are NOT_FOUND / NOT_VERIFIED | P0. Identity-proofing contract, signing ceremony, key custody, revoke/recovery and negative impersonation tests |
| User/API ingress | TLS 1.2+ (prefer 1.3), authenticated identity, scoped authorization, request integrity, rate limits, replay/idempotency, audit | VVN01 ApiSecurityConfig uses stateless HTTP Basic for /api/**; other routes are permitted by current config inspection; no verified TLS termination or resource-level owner checks | P0. HTTPS/cert evidence, per-resource auth tests, request signing or trusted TLS boundary, replay tests, route-by-route review |
| VVN01 case read/write | Tenant/owner/case scope, encryption at rest, transaction integrity, immutable audit | CaseRepository and JdbcCaseRepository operations are caseId-only; migrations V1–V3 lack tenant/owner fields. This is an authorization gap, not proof of a breach | P0. Identity/tenant contract, data migration plan (no guessing), cross-user/case tests, DB encryption evidence |
| VVN01 event/audit access | Authenticated actor, tenant/case ownership, append-only events, protected checkpoints | IntegrationLedgerService and JdbcIntegrationEventRepository queries are caseId-only; independent checkpoint protection not verified | P0. Scoped audit queries, signed checkpoints, rollback/tail-deletion/fork tests |
| VVN01 terminal ingress | Trusted terminal/workload identity, channel binding, scope, replay and idempotency | TerminalIngressService normalizes terminal input; trusted terminal identity binding remains an acceptance gap | P0. mTLS/workload identity, claimed-channel spoof tests, expiry/replay/idempotency tests |
| VVN01 analysis engines and internal calls | Authenticated service context, least privilege, integrity-bound inputs/outputs, trace IDs, version/policy references | Internal pipeline exists; end-to-end cryptographic envelope and per-engine authorization/audit coverage are not verified | P1. Engine-to-engine contract tests, identity propagation, tamper and unauthorized-call tests |
| Risk, Routing and Judge outputs | Signed/versioned policy context, immutable input/output provenance, authorized human gates | Policy and routing integrity gaps documented; encryption does not fix decision-policy defects. No judgment policy changes authorized by this matrix | P0/P1. Exact-policy digest, route authorization, replay and decision provenance tests |
| Database and schema migrations | Encryption at rest, separate key custody, DB least privilege, tenant isolation, migration audit, backup protection | VVN01 H2 file default and Docker Compose PostgreSQL 17 are present; at-rest encryption and key integration not verified. Compose profile behavior needs review | P0. Actual runtime storage inspection, volume/snapshot encryption proof, DB role tests, restore verification |
| Backups, snapshots and exports | Encrypted backup, separate backup identity/key, immutable retention controls, restore integrity | No verified production backup/KMS configuration or restore drill | P0. Encrypted backup artifacts, key recovery, tamper/restore and deletion/retention tests |
| UDE exchange envelope and payload | Canonical digest, source identity, recipient/audience binding, purpose, classification, expiry, signature/authenticated transport | UDE domain specification defines identity, provenance, digest, approval and handoff concepts; production adapters remain incomplete | P0. Signed envelope contract, canonicalization vectors, trusted identity/provenance and payload-byte verification |
| UDE audit and checkpoints | Durable append, independent signed checkpoint/head, tamper/rollback/fork detection | ExchangeAuditPort, AuditCheckpointStore and AuditCheckpointSignatureVerifier lack production implementations | P0. Persistent integration tests, checkpoint substitution/rollback/tail-deletion/fork tests, signing-key rotation |
| UDE handoff and receipts | Authenticated transport, recipient verification, durable idempotency, receipt signature, uncertain outcome reconciliation | HandoffGateway is an interface; HandoffIdempotencyService is orchestration only; durable store/transport adapter not found | P0. Duplicate/concurrent/restart/replay/timeout tests; signed receipt and reconcile-before-retry |
| UDE quarantine custody | Encrypted artifact store, immutable custody events, scoped access, retention/legal hold, governed release | QuarantineRepository is interface only; durable repository and custody enforcement not found | P0. Persistence, tenant isolation, tamper, retention, legal hold, release approval tests |
| UKRD reference records | Source provenance, authenticated writes, integrity/versioning, encrypted sensitive metadata, freshness audit | UKRD architecture requirements exist; no verified database/schema/connectors/refresh workers | P1. Schema review, source-signature/provenance tests, authenticated write path, stale/revoked lifecycle |
| Queue, event bus and async jobs | mTLS, producer/consumer identity, signed or authenticated message, scope, expiry, replay/idempotency, dead-letter audit | No production queue/broker deployment or end-to-end message security verified | P1. Broker ACL/TLS evidence, message tamper/replay/poison tests, durable DLQ and audit |
| Logs, traces and telemetry | Secret/PII minimization, redaction, access controls, encrypted storage, integrity, time sync, retention | No whole-system runtime log protection evidence; existing security design requires redaction and audit separation | P1. Secret scanning, log redaction tests, storage encryption, privileged tamper review |
| Secrets, passwords, tokens, OTP and private keys | Managed vault/KMS/HSM, no source/log/plaintext storage, scoped retrieval, rotation/revocation | No KMS/HSM or connected secret manager verified; production env vars include API username/password names | P0. Secret scan, vault access policy, rotation/revocation, exposure drills, key recovery |
| Admin/configuration/policy/model changes | Creator authorization for reserved actions, signed change set, separation of duties, before/after digest, rollback | TECGC defines the governance requirement; technical enforcement not verified | P0. Unauthorized amendment tests, exact digest approval, role separation, rollback/audit tests |
| Learning and simulation | Isolated datasets, identity and purpose controls, encryption, provenance, versioned artifacts, no self-approval | Mandatory learning/simulation architecture exists; per-engine runtime controls not verified | P1. Dataset isolation, leakage, poisoning, provenance, promotion gate and rollback tests |
| Build, dependencies and release artifacts | Trusted CI identity, protected secrets, artifact provenance/signature, dependency integrity, deployment approval | CI workflows exist; artifact signing/provenance and release identity controls not verified | P1. SBOM, dependency scan, signed build provenance, artifact verification and release approval |
| Cross-system handoffs | Mutual workload identity, contract version, purpose/scope, payload integrity, replay/idempotency, audit correlation | UDE is intended boundary; production handoff adapter and receipts not found | P0. End-to-end PDS/VVN01/UDE contract and negative authorization tests |
| Guardian/Sentinel/DESTROYER and oversight systems | Independent identities/keys, isolated audit, least privilege, protected control plane, scoped containment | Architecture responsibilities recorded; independent executable services and runtime controls not verified | P1. Independence, disablement-resistance, false-positive containment and recovery drills |
| External connectors and public submissions | Allow-listed destination, verified recipient, encrypted transport, scoped consent, exact human approval | No connector or automatic 165 submission is authorized; SafetyGateway prepares reports only | P0 before any connector. Destination verification, content review, approval, dispatch receipt and no-auto-submit tests |
| Mobile/desktop clients and local files | Secure transport, OS key store, local encryption, session controls, secure updates, privacy-preserving telemetry | No client-specific implementation evidence in this inventory | P2. Platform-specific storage/network/session/security tests |

## 3. Known high-priority gaps

### P0-A — VVN01 identity and resource authorization
- Case and event repository operations are keyed by case ID without authenticated principal/tenant/owner context in the inspected interfaces and JDBC adapters.
- API authentication does not establish object-level authorization.
- Encryption at rest or TLS cannot repair this authorization gap.
- Do not retrofit tenant ownership by guessing historical owners. Define a reconciliation and human review process first.

### P0-B — UDE durable integrity and handoff
- Durable audit/checkpoint/signature verification, idempotency storage, handoff transport/receipt and quarantine persistence remain missing production adapters.
- In-memory orchestration or unit tests do not establish durability, concurrency safety or independent checkpoint integrity.

### P0-C — Key custody and whole-action cryptographic envelope
- No verified KMS/HSM/secret manager, Creator signing identity, production certificate lifecycle or key recovery mechanism.
- Do not commit secrets, private keys, tokens, passwords or OTP values.
- Do not silently fall back to plaintext/unsigned operation.

### P0-D — Runtime coverage evidence
- No system-wide TLS, database/storage encryption, backup encryption, queue security, log protection or cross-system runtime proof is established by the current documents.
- Every verified claim must name the exact commit, environment, test/CI run and evidence artifact.

## 4. Acceptance test catalogue

1. TLS protocol/cipher/certificate validation, expiry, renewal, revocation and workload identity.
2. Encryption-at-rest proof for database, files, object stores, backups, snapshots and exports.
3. Field-level encryption/tokenization and authorized decrypt boundary tests where required.
4. KMS/key separation, rotation, revocation, backup, recovery, compromise and historical signature verification.
5. Creator identity spoofing, privilege escalation, unauthorized constitutional amendment and approval-digest mismatch.
6. Cross-user, cross-tenant, cross-case and cross-system authorization.
7. Message signature/origin, audience/scope, expiry, replay, duplicate and idempotency tests.
8. Audit append, tamper, deletion, rollback, fork, checkpoint substitution and trusted-time tests.
9. Secret/OTP/private-data leakage into logs, traces, test reports, CI artifacts and crash dumps.
10. Queue outage, broker impersonation, poison message, dead-letter and replay tests.
11. Database concurrent update, transaction atomicity, failover, backup/restore and tenant isolation.
12. Handoff timeout/uncertain delivery, signed receipt, reconciliation and retry tests.
13. Quarantine custody, retention/legal hold, access, release and recovery tests.
14. Learning/simulation dataset isolation, poisoning, model artifact integrity and production promotion gates.
15. Security-control outage and fail-closed tests; verify no plaintext or unsigned downgrade.
16. Independent ethics/security review and accountable human acceptance.

## 5. Execution order

1. Bind Creator identity and define authenticated approval envelope (design and test contract first).
2. Resolve VVN01 identity/tenant/owner/resource authorization contract and legacy-data reconciliation plan.
3. Deliver UDE durable audit/checkpoint, signature verification, idempotency, authenticated handoff/receipt and quarantine adapters.
4. Establish key custody and certificate/secret lifecycle design; external KMS/HSM selection requires separate authorization.
5. Inventory and instrument every API, DB, queue, backup, log, engine call, admin action and external connector.
6. Execute acceptance tests in isolated environments; record exact commit and CI.
7. Independent QA, human ethics/security review and authorized staging acceptance.
8. Production activation remains separately authorized by the Creator and must satisfy applicable law and human ethics.

## 6. Resource and permission register

| Resource | Purpose | Status | Approval boundary |
|---|---|---|---|
| KMS/HSM or managed key vault | Key custody, signing, rotation, revocation and recovery | NOT_CREATED / NOT_CONNECTED | Separate Creator authorization; cost, jurisdiction, access and recovery review |
| TLS certificates / workload identity | Transport and service authentication | NOT_CREATED / NOT_CONNECTED in this work | Requires owner, issuer, renewal, revocation and trust-boundary design |
| Database encryption / storage key | Protect persistent data and backups | NOT_VERIFIED | No new DB or production data change authorized |
| Queue/broker | Durable async exchange | NOT_SELECTED / NOT_CREATED | Requires workload identity, ACL, retention and failure model |
| External connector / public dispatch | Controlled data exchange | NOT_CONNECTED | Exact destination, purpose and human approval required |
| CI signing / artifact provenance | Build integrity and release trust | NOT_VERIFIED | Requires signing identity and release policy; no secret in repository |

## 7. Current non-actions and limitations

- No production keys, certificates, KMS/HSM, databases, queues, services, accounts, connectors or network endpoints were created or connected.
- No original branch was merged or modified by this matrix.
- No production data was migrated and no production deployment was performed.
- The charter and matrix are governance documents, not cryptographic enforcement.
- Exact runtime coverage remains UNKNOWN until independent test and environment evidence is attached.

## 8. Change history

- V1.0.0 — Initial whole-ecosystem coverage inventory aligned to TECGC V1.0.0; separates source findings, implementation gaps, verification evidence and deployment/runtime status.
