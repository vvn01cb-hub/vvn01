# UDE Core Domain (Java 17)

This is an isolated UDE implementation branch. It is not merged into PDS or VVN01.

## Implemented domain foundation

- Java 17, framework-neutral Maven module.
- Exchange identity, semantic contract version and immutable exchange envelope.
- Payload digest metadata with defensive copying.
- Validation issue/report models and validation consistency invariants.
- Provenance source and transformation records, immutable metadata and evidence-based reports.
- Independent trust dimensions and evidence-bearing trust transition policy.
- Exact-scope, time-bounded and revocable human approval model.
- Handoff lifecycle and receipt models separating dispatch, receipt and processing.
- Quarantine record, custody event, immutable transition and fail-closed lifecycle policy.
- Framework-neutral ports for contract registry, schema validation, provenance assessment, authorization policy, handoff, quarantine persistence and append-only audit.
- Read-only `ExchangePreflightService` that checks contract support, envelope time window, schema outcome, provenance and authorization.
- `ExchangePreflightResult` that reports blockers and is ready only when every required check passes.

## Preflight safety boundary

The preflight service does not dispatch data, persist records, create approvals or execute external actions. Unsupported contracts, envelopes outside their validity window, missing/mismatched reports, incomplete provenance and failed checks block readiness. A READY result only means the exchange may proceed to a separately implemented and authorized handoff step; it does not mean data was sent or accepted.

## Port boundary

Interfaces in `com.vvn01.ude.port` are adapter contracts only. They do not provide persistence, network transport, authorization-provider or audit-storage implementations. The handoff gateway is not invoked by preflight.

## Explicit non-goals

- No Spring Boot runtime, persistence adapter, transport adapter, digital-signature verification or network dispatch implementation.
- A digest records content identity metadata; it does not prove origin or factual truth.
- Trust labels do not independently authorize handoff.
- Transition policies validate proposed state changes; they do not persist events or execute actions.
- This module is not integrated with PDS or VVN01.

## Build and test

Run from this directory with Java 17+ and Maven:

```sh
mvn -q test
```

Verified GitHub Actions Java 17 Maven test runs:
- Run #22: complete test suite passed after correcting the envelope integrity fixture.
- Run #26: complete test suite passed after aligning provenance fixtures with domain constructors.
- Runs #29 and #30: preflight service and envelope-validity implementation passed.
- Run #32: complete suite passed with envelope expiry and not-yet-effective safeguards.
- Run #33: complete suite passed with fail-closed behavior for schema/provenance adapter exceptions and the latest preflight tests.

The README-only update's workflow run is separate; it does not change the Java source or test suite.

## Status

Implemented and CI-verified in isolated branch: domain models, quarantine transition policy, adapter ports, read-only preflight service and the test snapshots listed above.

Still pending: CI verification of the latest commit, broader API/serialization contract tests, concrete adapters, dependency/static analysis, security review and integration design approval.
