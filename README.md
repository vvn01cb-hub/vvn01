# VVN01 Scam Truth — Evidence First

VVN01 is an evidence-first scam-analysis and decision-support service built with Java 17+ and Spring Boot.

> Recovery note: this branch was reconstructed from the Library text export `TEXT_SOURCE_EXPORT.md`. It is not a byte-for-byte restoration of the original binary ZIP and is not a claim that an earlier release artifact was recovered.

## Core flow

`ScamInputController → InputCenter → JudgmentPipeline → JudgeEngine → ResultGenerator → CaseRepository`

The judgment pipeline composes:
- **Five Evidence:** 事證、源證、理證、心證、反證. Counter-evidence is actively considered; unknown information is not treated as proof of safety.
- **Three Lenses:** logic, criminal-psychology signals, and manipulation / behavioral intent. These are analysis lenses, not personality diagnoses.
- **Supporting engines:** Scam DNA, attack-chain, money-flow, scam-type, fact extraction, reference checks, confidence, and unknown-information analysis.
- **Risk and routing:** AUTO, HUMAN_REVIEW, HUMAN_FIRST.
- **Unified ingress:** API, LINE, WEB, mobile, and Cargo CLI use a canonical input envelope so transport metadata does not change the core judgment.
- **Audit and event ledger:** case records, audit records, and integration events.

## Governance

- Cargo AI output is assistive only. It is not independent evidence, official verification, or a final verdict.
- Risk thresholds, routing policy, and judgment rules remain governed; autonomous learning must not rewrite production decision policy.
- Unknowns and conflicting evidence remain visible and can trigger human review.
- Official verification and user confirmation remain separate from model analysis.

## Build and verification

Requirements: JDK 17+ and Maven or Gradle 9.0.0.

```bash
mvn -B test
gradle test
gradle bootJar
docker build -t scam-truth:local .
```

The recovered branch's GitHub Actions run passed Maven tests, Gradle tests, Gradle BootJar, and Docker image build. The Maven suite reported 20 tests with 0 failures and 0 errors.

The Gradle wrapper properties file is present, but the wrapper script and wrapper JAR were not included in the recovered text export. CI therefore provisions Gradle 9.0.0 directly.

## Recovery artifacts

- `recovery/V4.5_SOURCE_BUNDLE.md` — consolidated source text for all 93 extracted source entries.
- `RECOVERY_STATUS.md` — provenance, CI result, and remaining limitations.
- `Dockerfile` — multi-stage Java 17 container build.
