# P0 Identity, Tenant and Case Ownership Gap Register V1.0

**Status:** Source-audited gap register and implementation gate; no production identity model or schema change applied.
**Branch:** `work/pds-vvn01-parallel-remediation-2026-12-20`
**Audited baseline:** `62a116946294bee8784bd84125fb1aa52205317f`

## Confirmed observations

1. `CaseRepository` exposes `findById(caseId)` and `save(caseId, result)`; neither accepts an authenticated principal or tenant scope.
2. `JdbcCaseRepository` reads and writes `scam_cases` by `case_id` only.
3. `IntegrationLedgerService.findByCaseId` and `JdbcIntegrationEventRepository.findByCaseId` query by `case_id` only.
4. Migrations V1, V2 and V3 define case, audit and integration-event records without tenant/owner identity columns or ownership relationships.
5. `ApiSecurityConfig` requires authentication for `/api/**`, but permits all non-API routes. This configuration alone does not establish resource-level authorization or case ownership.
6. Existing API authentication uses HTTP Basic/stateless configuration. A complete multi-user/tenant identity, role, membership, lifecycle, revocation and scoped authorization model is not demonstrated by these files.

These observations establish an authorization-design gap in the inspected code. They do not prove that an attacker has accessed another user's case or that any breach occurred.

## Required independent contracts

- Authenticated principal identity must be established by a trusted identity provider/adapter; request-supplied owner or tenant IDs are never trusted as authority.
- Every case, audit event, integration event, attachment and export must be scoped to a tenant and authorized subject/service identity.
- Resource authorization must be checked on every read, write, event query, replay, export and background job.
- Cross-tenant access must fail closed without revealing whether another tenant's case exists.
- Service-to-service identities must be distinct, purpose-scoped, least-privilege and revocable.
- Ownership transfer, delegated access, retention, legal hold and account deletion require explicit lifecycle rules and audit.
- Migration strategy must preserve existing records; legacy rows require a quarantined/controlled ownership reconciliation path, not guessed ownership.
- Tests must cover horizontal and vertical privilege escalation, case-ID enumeration, event endpoints, retries, asynchronous tasks, export paths and tenant context propagation.

## Implementation sequence

1. Define I&A identity and tenant model; identify trusted issuer/subject/tenant claims and service identities.
2. Define authorization policy contract and deny-by-default behavior.
3. Define additive schema migration and legacy-row reconciliation policy.
4. Thread principal/tenant context through controller → InputCenter → repositories → audit/event ledger.
5. Add database constraints/indexes and transaction boundaries for ownership.
6. Add integration tests with at least two tenants and distinct users, including negative access tests.
7. Obtain independent security review and human owner approval before any production migration or deployment.

## Explicit constraints

- Do not infer tenant ownership from case IDs, IP addresses, channel names or user-provided fields.
- Do not backfill legacy records to a guessed owner.
- Do not weaken existing authentication or permit unauthenticated API access.
- No production schema migration, production data mutation, identity-provider connection or new external account is authorized by this gap register.

## Follow-up source audit — 2026-12-20

**Audited branch HEAD:** `c1cac63478b7c0298058fcf38f829d3b21a24978`

The following source-level details were confirmed after the original gap register was written:

1. `ScamInputController.getCase(caseId)` calls `CaseRepository.findById(caseId)`; `getEvents(caseId)` calls `IntegrationLedgerService.findByCaseId(caseId)`. Neither passes an authenticated principal or tenant scope.
2. `TerminalController` accepts a caller-provided case ID and passes it to `TerminalIngressService`; the canonical `InputCenter` then checks/reuses the case by case ID only.
3. `JdbcCaseRepository` selects and updates `scam_cases` by `case_id` only. `JdbcIntegrationEventRepository` selects events by `case_id` only.
4. Migrations V1–V3 contain no tenant ID, owner subject, membership, or service identity columns. The audit and event records likewise have no tenant scope.
5. `ApiSecurityConfig` authenticates all `/api/**` routes using HTTP Basic, but authentication is not equivalent to per-case authorization. The inspected configuration does not define tenant roles or resource ownership checks.
6. `application-prod.properties` obtains Basic credentials from environment variables. This is preferable to hard-coded credentials, but does not provide per-user identities, credential rotation evidence, or tenant isolation.
7. `spring.servlet.multipart.max-file-size` and `max-request-size` are set to 1MB in the general properties, but no upload controller, attachment repository, quarantine service, malware scanner, or attachment lifecycle was found in the inspected source tree. A size limit alone is not attachment security.
8. The API's case-read and event-read endpoints are protected by authentication but remain unscoped by resource ownership in the inspected repository calls. This is a confirmed design gap, not evidence of an observed breach.

### Immediate disposition

- **P0 — resource authorization:** BLOCKED pending a trusted identity/tenant contract and safe legacy-record ownership reconciliation.
- **P0 — case and event data access:** NOT IMPLEMENTED; case ID is currently the only repository scope.
- **P1 — attachment intake:** NOT IMPLEMENTED; multipart limits exist but no ingestion/quarantine pipeline was found.
- **P1 — service identities:** NOT IMPLEMENTED / NOT VERIFIED; current Basic auth configuration does not establish distinct least-privilege service principals.
- **P1 — distributed rate limiting:** PARTIAL; the current filter uses in-memory per-process counters keyed by remote address. It is not a distributed tenant-aware quota.
- **Frontend DLP:** NOT FOUND in this repository tree; the API's input masking does not establish browser-side masking.

### Safe next implementation gate

Before coding tenant ownership into repositories, obtain and document:
- trusted identity issuer and immutable subject claim;
- tenant membership and role semantics;
- whether one user may belong to multiple tenants;
- service-account identity and permission model;
- handling of pre-existing cases with unknown owners;
- access policy for case reads, event reads, updates, exports, retention and legal holds.

Do not infer these values from case IDs, IP addresses, request bodies, or the current single Basic-auth user. Until this contract exists, do not add a guessed tenant migration or silently assign legacy cases. Keep API access authenticated and fail closed for any newly introduced scoped endpoint.



## Follow-up source audit — current remediation HEAD 2026-12-20

**Audited branch HEAD:** `0890fe5022a7ed1e15ecdc6f5980b4d57f475537`

The following points were rechecked against the current branch source:

1. `ApiSecurityConfig` still uses stateless HTTP Basic and authenticates `/api/**`; no tenant-aware authorization manager, user-to-tenant membership resolver, or per-resource authorization check is present in the inspected API path.
2. `ScamInputController` exposes case and event reads by caller-supplied `caseId`, then invokes repository/ledger methods that scope only by that ID. `TerminalController` accepts a caller-supplied `caseId` and routes analysis through `TerminalIngressService` / `InputCenter`, where existing-case reuse is also by case ID only.
3. `JdbcCaseRepository` persists the complete `AnalysisResult` payload, which still contains the masked case text. Therefore the current masking/audit changes do not yet satisfy a strict “store only deidentified risk features and results” requirement. Existing legacy rows have not been migrated or purged.
4. `JdbcAuditRepository` now writes a metadata-only projection rather than serializing the complete `AnalysisResult`; this is a meaningful reduction, but the schema-level retention, access controls, tamper evidence and privacy review are still outstanding.
5. `ExternalDataEgressPolicy` is present as a default-deny policy primitive with endpoint allowlist, purpose, sanitized-payload, attachment and classification checks. In the inspected source tree no outbound AI/API adapter or HTTP client call site was identified that invokes this policy. It is therefore **PARTIAL / NOT WIRED**, not an end-to-end egress control. No external endpoint is approved or connected by this change.
6. The inspected source tree still contains no browser frontend entry point, upload controller, attachment quarantine/scanning pipeline or tenant-aware identity provider integration.

### Current disposition

- **P0 — tenant/resource authorization:** BLOCKED; do not invent tenant IDs, assign legacy ownership, or ship a guessed identity contract.
- **P0 — external data egress:** PARTIAL; policy primitive exists and has unit tests, but no outbound adapter is wired to it. Default-deny at the primitive does not protect a call path that bypasses it.
- **P0 — strict data minimization:** PARTIAL; raw input is masked before canonical processing and audit payload is metadata-only, but case payload still stores masked conversation text.
- **P1 — frontend DLP and attachment controls:** NOT FOUND in this backend repository.
- **P1 — service identities and least-privilege database access:** NOT VERIFIED / NOT IMPLEMENTED in the inspected configuration.
- **P1 — distributed tenant-aware rate limiting:** PARTIAL; existing in-memory per-process limiting is not a distributed quota.
- **P0 decision-integrity cases V-24/V-26:** remain skipped pending explicit policy approval; do not unskip or change decision rules merely to increase the passing-test count.

### Safe next action

Proceed only after the system owner supplies the trusted identity/tenant contract and the authoritative frontend/attachment repository location. In parallel, outbound integrations must be inventoried by their actual adapter/call site; each discovered outbound call must be wrapped by the egress policy and tested for deny-by-default behavior. Until those call sites exist, keep the egress policy marked NOT WIRED and do not represent it as a complete external-data boundary.


## Follow-up outbound adapter trace — 2026-12-20

The current remediation branch was checked at HEAD `c818034f3b5a9e6ef5775d9916e668c36935bf9f`.

1. `JudgmentPipeline` injects and invokes `CargoAiGateway.assess(...)` during analysis.
2. The only concrete implementation found in the current source tree is `NoopCargoAiGateway`, which returns `NOT_CONNECTED`. No concrete HTTP client, SDK client, remote Cargo adapter, webhook sender, or external AI transport was found in the inspected Java source and build dependencies.
3. `CargoAiRequest` includes `caseId`, `normalizedText`, extracted claims, unknowns and risk level. If a real remote adapter is introduced later, this request must not be forwarded until its classification, minimization, purpose, endpoint identity and approval are validated.
4. The existing `ExternalDataEgressPolicy` is not invoked by `JudgmentPipeline` or by `CargoAiGateway` in the inspected call path. Therefore the current runtime remains local/no-op for Cargo AI, but the policy does not yet enforce future implementations automatically.
5. The 165 SafetyGateway only returns a user-facing official URL and instructions; no automatic outbound submission or external HTTP request was found in that class.

### Updated egress disposition

- **Cargo AI transport:** NOT CONNECTED (only Noop implementation found).
- **External egress policy:** IMPLEMENTED AS A POLICY PRIMITIVE; NOT WIRED TO THE CARGO GATEWAY CALL SITE.
- **Current external transmission through Cargo AI:** no transport path identified in the inspected source; this is a source finding, not a network-level runtime test.
- **Required acceptance before enabling any remote adapter:** adapter must fail closed when policy denies; test allowlisted and unapproved endpoint IDs, missing purpose, unmasked/unsanitized text, raw attachments, confidential/restricted classifications, timeouts, retries, logging redaction and error fallback. Do not add a real endpoint or enable transmission without explicit endpoint/workspace approval.


## Follow-up source audit — exact remediation baseline fb22ddc8d5c21167c9ebce3a09ccbe8fc0363698 (2026-12-20)

**Audited source ref:** `fb22ddc8d5c21167c9ebce3a09ccbe8fc0363698` on `work/pds-vvn01-parallel-remediation-2026-12-20`.

The current source still confirms the P0 gap:

1. `src/main/java/com/scamtruth/casefile/CaseRepository.java` exposes only `findById(caseId)` and `save(caseId, result)`; no principal, subject, tenant, role, or authorization context is accepted.
2. `src/main/java/com/scamtruth/casefile/JdbcCaseRepository.java` selects, updates, and inserts using `case_id` only. No tenant/owner predicate is applied.
3. `src/main/java/com/scamtruth/controller/ScamInputController.java` exposes case and event reads by caller-supplied `caseId`; neither method passes a trusted identity or tenant scope to the repository/service.
4. `src/main/java/com/scamtruth/controller/TerminalController.java` accepts caller-supplied `caseId` for terminal ingress. This is another path that must receive the same authorization context at the canonical boundary.
5. `src/main/java/com/scamtruth/security/ApiSecurityConfig.java` requires HTTP Basic authentication for `/api/**`, but does not establish per-resource ownership or tenant authorization.

**No safe tenant migration can be inferred from the current source.** The repository has no trusted issuer/subject/tenant contract, no tenant membership model, and no safe owner mapping for existing records. Therefore this audit intentionally makes no source/schema change and does not assign legacy cases to a guessed tenant.

### Current acceptance blockers

- Trusted identity issuer and immutable subject claim: NEEDS_DECISION.
- Tenant membership and multi-tenant user semantics: NEEDS_DECISION.
- Role and service-account permission model: NEEDS_DECISION.
- Legacy case/event ownership reconciliation: BLOCKED; unresolved rows must remain unresolved or quarantined.
- Tenant-scoped repository and event APIs: NOT_IMPLEMENTED.
- Cross-tenant negative integration tests: NOT_IMPLEMENTED.

### Exact-commit CI evidence

GitHub Actions run `50618980787` for this exact commit completed successfully. Its `test-and-build` job reports Maven tests, ESIVS Engine Catalog Completeness Gate, Gradle tests, BootJar, and Docker build all completed with success. This certifies the CI workflow at this commit only; it does not close the P0 authorization gap, certify production security, or prove runtime/deployment status.

### Disposition

P0 remains **BLOCKED / NOT_IMPLEMENTED** until the trusted identity and tenant contract is explicitly defined and reviewed. Keep existing API authentication enabled. Do not add a guessed tenant column default, owner backfill, production migration, or permissive fallback.
