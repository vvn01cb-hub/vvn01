# VVN01 V4.5 Evidence-First Recovery Status

## Branch and protection
- Branch: `recovery/v4.5-evidence-first`
- The repository default branch `main` remains unchanged.
- Current recovery tree: 96 files.

## Source provenance
This branch was reconstructed from the Library text export `TEXT_SOURCE_EXPORT.md`. The export contained 93 extracted text entries labelled `scam-truth-java-v4.5-evidence-first-benchmark.zip`.

The original binary ZIP was not available in the current execution session. This is therefore a text-source recovery, not a byte-for-byte restoration of the original ZIP or proof of an earlier release tag.

## Recovered content
- All 93 extracted source entries restored into their original paths.
- `recovery/V4.5_SOURCE_BUNDLE.md` preserves all 93 source paths and text blocks in one consolidated artifact.
- Maven and Gradle build descriptors, Docker Compose, CI workflow, SQL migrations, tests, Cargo agent/contract documentation, benchmark files, and deployment documentation are present.
- Added a multi-stage Java 17 `Dockerfile`.
- Added `RECOVERY_STATUS.md` and recovery provenance documentation.

## CI validation
GitHub Actions run: https://github.com/vvn01cb-hub/vvn01/actions/runs/50539529274

Validated on Java 17:
- Maven test: **20 tests, 0 failures, 0 errors**.
- Gradle test: passed.
- Gradle BootJar: passed.
- Docker image build: passed.

This validates the recovered branch at the tested commit. It does not establish production deployment, external service integration, security certification, or release equivalence to the unavailable original ZIP.

## Known limitations
- `gradle/wrapper/gradle-wrapper.properties` is present, but `gradlew` and `gradle/wrapper/gradle-wrapper.jar` were not present in the recovered text export. CI provisions Gradle 9.0.0 directly.
- The original binary ZIP and its byte-level hashes could not be compared.
- Runtime deployment and live integrations have not been independently acceptance-tested.

## Governance
- The original `main` branch is intentionally left unchanged.
- This branch is for recovery and review.
- Core judgment policy, risk thresholds, routing rules, and autonomous-learning governance remain human-governed. Recovered source does not authorize automatic production-policy changes.
