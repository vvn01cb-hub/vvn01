# PDS Enterprise Security and Privacy Control Baseline V1.0

Date: 2026-12-20
Target: future bank and enterprise integration
Status: architecture approved; one server-side masking slice implemented; not production-ready.

## Principles
1. Privacy by default and minimum necessary data.
2. Browser masking is a usability control; mandatory server-side masking remains the security boundary.
3. Raw source content must not enter ordinary logs, audit payloads, analytics or unapproved third-party endpoints.
4. If legal evidence preservation is required, use a separate access-controlled evidence vault with purpose limitation, encryption, retention, legal hold and audited retrieval.
5. Regex masking is heuristic and cannot guarantee detection of every secret.
6. External AI and third-party egress are deny-by-default.
7. No privacy/security change silently alters Five Evidence, Three Lens, confidence, risk weights, routing thresholds or Judge authority.

## Twelve controls and current status

| # | Control | Source evidence / gap | Status |
|---|---|---|---|
| 1 | Front-end DLP | Server-side SensitiveInputMaskingService added; browser pre-submit masking/preview not present. | PARTIAL |
| 2 | Data minimization | InputCenter masks canonical input before analysis/persistence; audit payload excludes case text. Legacy records are not migrated/purged. | PARTIAL |
| 3 | External boundary | ExternalDataEgressPolicy added with default-deny endpoint allowlist, purpose, classification, sanitized-payload and raw-attachment checks. No external call sites or attachment quarantine pipeline are present yet. | PARTIAL |
| 4 | Official directory | SafetyGateway has a hard-coded 165 entry; bank directory, provenance and freshness workflow absent. | PARTIAL |
| 5 | Phrase/script detection | Keyword, Scam DNA, Three Lens and MoneyFlow engines exist; whole-case context expansion remains incomplete. | PARTIAL |
| 6 | Risk output | RiskEngine, JudgeDecision and SafetyGateway exist; complete reason coverage and regression need verification. | PARTIAL |
| 7 | Least privilege | API authentication exists; fine-grained roles, service identities, tenant isolation and DB permissions not verified. | PARTIAL |
| 8 | Secret management | Environment/Secret Manager wiring and rotation not verified; no claim of a complete secret scan. | NOT_TESTED |
| 9 | Rate limiting | In-memory per-instance RateLimitFilter and request validation exist; distributed enforcement and trusted proxy handling remain. | PARTIAL |
| 10 | Audit | JdbcAuditRepository now writes metadata-only payload; schema-level retention and tamper-evidence remain. | PARTIAL |
| 11 | Safe degradation | HIGH/CRITICAL recommends human help; conflict/unknown fail-closed policy and handoff tests remain. | PARTIAL |
| 12 | Change governance | Masking and persistence tests added; current CI pending; signed rule releases and full scam/benign corpus incomplete. | PARTIAL |

## Implemented source changes
- SensitiveInputMaskingService: masks Taiwan ID-shaped values, labeled bank-account values, labeled passwords/OTP codes, and Luhn-valid payment-card numbers.
- ScamInputController applies masking at API ingress.
- InputCenter repeats masking at shared canonical ingress so other terminal adapters cannot bypass it.
- JdbcAuditRepository no longer serializes the full AnalysisResult; payload is metadata-only.
- IntegrationLedgerService ingress marker now states raw-preserved=false and input-sanitized=true.
- Tests cover masking patterns and ensure sensitive input is absent from the persisted AnalysisResult.
- ExternalDataEgressPolicy denies by default and permits only configured endpoint IDs with a stated purpose, sanitized payload, no raw attachment, and PUBLIC/DEIDENTIFIED classification. It is a policy primitive; no external endpoint is connected or invoked.

This is heuristic masking, not certified DLP. It does not claim full coverage of every account format, non-Taiwan IDs, arbitrary passwords, image/PDF OCR, audio, QR codes, archives or encrypted attachments.

## Next implementation sequence

### P0 — privacy and egress
1. Browser pre-submit masking/warning and preview; server-side masking remains mandatory.
2. File-upload policy for OCR, images, PDFs, audio, QR codes and archives; quarantine unknown/unsupported files.
3. Extend ExternalDataEgressPolicy with a governed ExternalEndpointRegistry carrying endpoint owner, region, retention terms, legal basis, approved fields and approval expiry; wire it into every future outbound adapter.
4. Only send minimized Context Analysis Packages to explicitly approved endpoints.
5. Define retention, deletion, legal hold and legacy-record remediation for any old unmasked content.

### P1 — identity and operations
6. Role/permission matrix, tenant isolation, case ownership, service identities and database least-privilege roles.
7. Environment injection or Secret Manager, rotation and CI secret scanning.
8. Shared/distributed rate limiting for multi-instance deployment and explicit trusted-proxy policy.
9. Structured security events, tamper-evident audit, correlation IDs, redaction tests and retention controls.
10. Fail-closed human handoff for unresolved conflicts, missing provenance, high risk and low confidence. Do not change existing thresholds without separate approval.

### P2 — enterprise readiness
11. Versioned official directory: legal name, brand, official domain, customer service channel, source URL/class, last checked, next review, reviewer, diff and status.
12. Signed rule/lexicon releases, approval, semantic versioning, rollback and scam/benign regression corpus.
13. Enterprise contracts: authentication, tenant boundaries, schema, retention, encryption, incident notification, availability, recovery, audit export and support responsibilities.

## Bank/enterprise acceptance gates
- No raw personal data in logs, audit payloads, metrics, traces, exceptions or unapproved outbound requests.
- Approved data-flow diagram and inventory by security/privacy/legal owners.
- Tenant isolation, least privilege, secret rotation, encryption, backup/restore, deletion and legal-hold tests pass.
- DLP tests cover true/false positives, obfuscation, multilingual text and attachment/OCR.
- Egress allowlist and deny-by-default tests pass.
- Official directory entries trace to authoritative sources and enforce freshness.
- Risk/routing changes have human approval, versioned regression and rollback.
- Incident response, breach notification, audit export and continuity rehearsed.
- Independent security review and bank vendor-risk review completed before production.

## Verification
Branch: work/pds-vvn01-parallel-remediation-2026-12-20
Latest source commit: 2d546abb0d6b4160decced665c57fb6136fdc5eb
Earlier masking CI run 50615278619 was cancelled. Current egress-policy CI run 50615963853 was queued at inspection; no pass claimed.
Runtime/deployment: not deployed; no bank connection or production credentials configured.
