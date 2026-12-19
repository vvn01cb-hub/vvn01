# VVN01 Scam Truth — Evidence First

VVN01 is an evidence-first scam-analysis and decision-support service built with Java 17+ and Spring Boot.

> Recovery note: this branch was reconstructed from the Library text export `TEXT_SOURCE_EXPORT.md`. It is not a byte-for-byte restoration of the original binary ZIP.

## Core flow

`ScamInputController → InputCenter → JudgmentPipeline → JudgeEngine → ResultGenerator → CaseRepository`

The judgment pipeline composes:
- **Five Evidence:** 事證、源證、理證、心證、反證. Counter-evidence is actively considered; unknown information is not treated as proof of safety.
- **Three Lenses:** logic, criminal-psychology signals, and manipulation / behavioral intent. These are analysis lenses, not personality diagnoses.
- **Supporting engines:** Scam DNA, attack-chain, money-flow, scam-type, fact extraction, reference checks, confidence, and unknown-information analysis.
- **Risk and routing:** AUTO, HUMAN_REVIEW, HUMAN_FIRST.
- **Unified ingress:** API, LINE, WEB, mobile, and Cargo CLI use a canonical input envelope.
- **Audit and event ledger:** case records, audit records, and integration events.

## Governance
- Cargo AI output is assistive only, not independent evidence, official verification, or a final verdict.
- Risk thresholds, routing policy, and judgment rules remain governed; autonomous learning must not rewrite production decision policy.
- Unknowns and conflicting evidence remain visible and can trigger human review.

## Build and verification

Requirements: JDK 17+.

On macOS/Linux use `./gradlew`; on Windows use `gradlew.bat`. These bootstrap pinned Gradle 9.0.0 if it is not cached. They are lightweight launchers, not the official Gradle Wrapper.

```bash
./gradlew test
./gradlew bootJar
mvn -B test
docker build -t scam-truth:local .
```

The last verified CI run before the launcher follow-up passed Maven tests, Gradle tests, Gradle BootJar, and Docker image build. A fresh CI run validates the follow-up.


## API security baseline

All `/api/**` endpoints require HTTP Basic authentication. For local development, Spring Security generates a one-time password at startup unless explicit test/development credentials are configured. Do not expose a development instance to the public internet.

When using the `prod` profile, provide both `SCAMTRUTH_API_USERNAME` and `SCAMTRUTH_API_PASSWORD` through a deployment secret manager; the production profile intentionally fails to resolve these credentials when they are absent. Use TLS at the deployment edge and never send Basic credentials over plaintext HTTP.

This is a single shared service account baseline, **not** per-user or per-case authorization. Multi-tenant deployments must add an identity provider and ownership/tenant checks before exposing case reads to multiple customers.

## Recovery artifacts
- `recovery/V4.5_SOURCE_BUNDLE.md` — consolidated text for 93 extracted source entries.
- `RECOVERY_STATUS.md` — provenance, CI result, and remaining limitations.
- `Dockerfile` — multi-stage Java 17 container build.
