# UDE Core Domain (Java 17)

This directory is an isolated first implementation increment for UDE. It is not merged into PDS or VVN01.

## Implemented domain foundation

- Java 17 / framework-neutral Maven module.
- Validated exchange identifier and semantic contract version.
- Immutable payload-integrity metadata with defensive byte-array copying.
- Immutable exchange envelope with mandatory-field and time-range checks.
- Validation issue/report and provenance metadata/report types.
- Independent trust dimensions and evidence-bearing trust transition policy.
- Exact-scope, expiring/revocable human approval value object.
- Handoff lifecycle and receipt models that distinguish dispatch, receipt and processing.
- Quarantine record, custody-event model, and fail-closed quarantine transition policy.
- Framework-neutral ports for contract lookup, schema/provenance assessment, authorization checks, handoff, quarantine persistence and append-only audit.
- JUnit 5 tests covering selected version, digest, approval, trust/handoff transitions and quarantine safeguards.

## Port boundary

The interfaces in `com.vvn01.ude.port` are contracts only. They do not contain persistence, network, authorization-provider or audit-storage implementations. In particular, the handoff gateway is an adapter boundary and is not invoked by the domain model or policy classes.

## Explicit non-goals

- No Spring Boot, persistence adapter, transport adapter, signature verification, or network dispatch implementation.
- A digest records content identity metadata; it does not prove origin or factual truth.
- Trust labels are independent observations and do not independently authorize handoff.
- Transition policies validate proposed state changes; they do not persist events or execute actions.
- This module is not yet integrated with PDS or VVN01.

## Build and test

Run from this directory with a Java 17+ JDK and Maven:

```sh
mvn -q test
```

GitHub Actions Java 17 Maven test workflow passed:
- Run #12: successful unit-test job for the source and test changes through commit `756ee9b`.
- Run #13: successful unit-test job after the README update, including checkout, Java 17 setup and `mvn test`.

This confirms the CI test workflow for these commits; it does not establish deployment or runtime integration.

## Status

Domain foundation, quarantine transition safeguards, adapter port contracts and CI test execution are complete for this isolated increment.
Pending: broader invariant tests, API/serialization contract tests, concrete adapters, dependency/static analysis, security review and integration design approval.
