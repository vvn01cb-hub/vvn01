# UDE Core Domain (Java 17)

This directory is an isolated first implementation increment for UDE.

## Scope in this increment

- Java 17 / framework-neutral Maven module.
- Validated exchange identifier and semantic contract version.
- Immutable payload-integrity metadata with defensive byte-array copying.
- Minimal immutable exchange envelope with required-field and time-range checks.
- Trust-state labels only; no implicit trust escalation.

## Explicit non-goals

- No Spring Boot, persistence, transport, cryptographic digest calculation, signature verification,
  authorization decision, or network dispatch implementation.
- A digest records content identity metadata; it does not prove origin or factual truth.
- Trust labels are not a linear ladder and do not independently authorize handoff.
- This module is not yet integrated with PDS or VVN01.

## Build

Run from this directory with a Java 17+ JDK and Maven:

```sh
mvn -q -DskipTests package
```

This command is documented only; CI/compilation has not yet been run for this branch.

## Status

Implementation foundation committed on branch `ude/core-domain-v1.0`.
Unit tests, state-transition policies, provenance models, scoped approval, quarantine,
ports/adapters, and verified CI remain pending.
