# VVN01 V4.5 Evidence-First Recovery Status

## Branch and protection
- Branch: `recovery/v4.5-evidence-first`
- The repository default branch `main` remains unchanged.
- Recovery tree had 96 files before this follow-up; two launcher files and documentation updates are being added.
- No Pull Request is open.

## Source provenance
This branch was reconstructed from the Library text export `TEXT_SOURCE_EXPORT.md`, containing 93 extracted source entries. The original binary ZIP was not available. This is text-source recovery, not byte-for-byte restoration or proof of an earlier release artifact.

## Recovered content
- 93 extracted source entries restored into their original paths.
- `recovery/V4.5_SOURCE_BUNDLE.md` consolidates all 93 source paths and text blocks.
- Maven/Gradle descriptors, Docker Compose, CI, SQL migrations, tests, Cargo documentation, benchmarks, and deployment documentation are present.
- Multi-stage Java 17 Dockerfile is included.
- `gradlew` and `gradlew.bat` bootstrap pinned Gradle 9.0.0 when not cached. These are lightweight launchers, not the official Gradle Wrapper and do not use a wrapper JAR.

## CI validation
Last verified successful run before this follow-up:
- Run #18: https://github.com/vvn01cb-hub/vvn01/actions/runs/50539784799
- Commit: `a9859643f9e3b53148ffdf2c8744e2c453cb811a`
- Result: success.
- Maven test: 20 tests, 0 failures, 0 errors; Gradle test, Gradle BootJar, and Docker build passed.

A fresh CI run is triggered by the follow-up commit. Its result must be checked before treating the updated branch as revalidated.

## Known limitations
- Launchers are bootstrap scripts, not the official Gradle Wrapper; the wrapper JAR was absent from the text export.
- Original binary ZIP and byte-level hashes could not be compared.
- Runtime deployment and live integrations have not been independently acceptance-tested.
- CI success does not establish production deployment, external integration, security certification, or release equivalence to the unavailable original ZIP.

## Governance
- `main` remains unchanged; this branch is for recovery and review.
- Core judgment policy, risk thresholds, routing rules, and autonomous-learning governance remain human-governed. Recovery does not authorize automatic production-policy changes.
