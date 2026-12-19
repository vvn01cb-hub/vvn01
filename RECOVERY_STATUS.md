# VVN01 V4.5 Evidence-First Recovery Status

## Branch
`recovery/v4.5-evidence-first`

## Source provenance
This recovery branch is reconstructed from the Library text export `TEXT_SOURCE_EXPORT.md` (created 2026-12-16). The export contains 93 extracted text entries labelled `scam-truth-java-v4.5-evidence-first-benchmark.zip`.

The original binary ZIP was not available in the current execution session. Therefore this branch is a text-source recovery, not a byte-for-byte restoration of the original ZIP.

## Uploaded recovery artifacts
- `recovery/V4.5_SOURCE_BUNDLE.md`: consolidated text bundle preserving all 93 source paths and extracted text blocks.
- Build descriptors: `pom.xml`, `build.gradle`, `settings.gradle`, `docker-compose.yml`.
- Core Java sources restored into their original package paths, including InputCenter, FiveEvidence, ThreeLens, Scam DNA, Risk/Routing/Judge pipeline, result generation, controllers, persistence, security, and supporting engines.
- Resource configuration and database migration files are present in the branch.

## Validation status
- GitHub branch creation and file commits: verified.
- Source export parsing: 93 unique source entries found.
- Maven/Gradle compilation and automated tests: not verified in this environment.
- The extracted export does not include the Gradle wrapper JAR; do not assume `./gradlew` is ready.
- Do not treat historical test reports or earlier progress claims as validation of this recovered branch.

## Governance and safety
- The original `main` branch was not modified.
- This branch is for recovery and review only.
- Core judgment policy, risk thresholds, routing rules, and autonomous learning governance must remain human-governed; no recovered artifact authorizes automatic production-policy changes.
