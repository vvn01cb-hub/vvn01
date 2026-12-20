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
