# UDE Core Domain (Java 17)

This directory is an isolated first implementation increment for UDE.

## Implemented domain foundation

- Java 17 / framework-neutral Maven module.
- Validated exchange identifier and semantic contract version.
- Immutable payload-integrity metadata with defensive byte-array copying.
- Immutable exchange envelope with mandatory-field and time-range checks.
- Validation issue/report and provenance metadata/report types.
- Independent trust dimensions and evidence-bearing trust transition policy.
- Exact-scope, expiring/revocable human approval value object.
- Handoff lifecycle and receipt models that distinguish dispatch, receipt and processing.
- Quarantine record and custody-event models with evidence requirements.
- JUnit 5 tests covering selected version, digest, approval and state-transition invariants.

## Explicit non-goals

- No Spring Boot, persistence, transport, cryptographic digest calculation, signature verification,
  authorization decision service, or network dispatch implementation.
- A digest records content identity metadata; it does not prove origin or factual truth.
- Trust labels are not a linear ladder and do not independently authorize handoff.
- The transition policies validate state/event proposals; they do not persist events or execute actions.
- This module is not yet integrated with PDS or VVN01.

## Build and test

Run from this directory with a Java 17+ JDK and Maven:

```sh
mvn -q test
```

The test sources are committed, but Maven test execution and CI have not yet been verified.

## Status

Implementation foundation committed on branch `ude/core-domain-v1.0`.
Pending: broader invariant tests, API/serialization contract tests, persistence ports/adapters,
security review, dependency/static analysis, CI verification and integration design approval.
