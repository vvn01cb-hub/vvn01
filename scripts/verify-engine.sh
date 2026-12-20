#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<'USAGE'
Usage:
  bash scripts/verify-engine.sh --all
  bash scripts/verify-engine.sh --catalog
  bash scripts/verify-engine.sh --linked
  bash scripts/verify-engine.sh <engine-id>

Modes:
  --all       Run the complete Maven test suite.
  --catalog   Run the verification-platform registry and anti-empty-suite gate.
  --linked    Run the complete linked JudgmentPipeline test suite.
  <engine-id> Run the mapped test method/class for one engine.

Engine IDs:
  five-evidence three-lens scam-dna fact-extraction counter-evidence unknown
  confidence judge attack-chain money-flow scam-type keyword reference-check
  verification-action core-optimization risk routing integration-integrity
USAGE
}

mode="${1:---all}"
case "$mode" in
  --all) exec mvn -B test --no-transfer-progress ;;
  --catalog) exec mvn -B -Dtest=EngineVerificationPlatformTests test --no-transfer-progress ;;
  --linked) exec mvn -B -Dtest=JudgmentPipelineTests test --no-transfer-progress ;;
  five-evidence) exec mvn -B '-Dtest=EngineContractSmokeTests#fiveEvidenceEngineProducesAllFiveEvidenceGroups' test --no-transfer-progress ;;
  three-lens) exec mvn -B '-Dtest=EngineContractSmokeTests#threeLensEngineReturnsIndependentLensSignals' test --no-transfer-progress ;;
  scam-dna) exec mvn -B '-Dtest=EngineContractSmokeTests#scamDnaEngineExtractsSixStructuralSignals' test --no-transfer-progress ;;
  fact-extraction) exec mvn -B -Dtest=FactExtractionEngineTests test --no-transfer-progress ;;
  counter-evidence) exec mvn -B '-Dtest=EngineContractSmokeTests#counterEvidenceDoesNotTreatOfficialSelfClaimAsIndependentVerification' test --no-transfer-progress ;;
  unknown) exec mvn -B '-Dtest=EngineContractSmokeTests#unknownEngineKeepsSourceAndNoticeUnknownsVisible' test --no-transfer-progress ;;
  confidence) exec mvn -B -Dtest=ConfidenceEngineTests test --no-transfer-progress ;;
  judge) exec mvn -B '-Dtest=EngineContractSmokeTests#judgeEngineProducesDecisionFromAnExplicitEvidenceMatrix' test --no-transfer-progress ;;
  attack-chain) exec mvn -B '-Dtest=EngineContractSmokeTests#attackChainEngineBuildsOrderedStagesFromDnaSignals' test --no-transfer-progress ;;
  money-flow) exec mvn -B '-Dtest=EngineContractSmokeTests#moneyFlowEngineSeparatesPaymentFeeAndWithdrawalStages' test --no-transfer-progress ;;
  scam-type) exec mvn -B '-Dtest=EngineContractSmokeTests#scamTypeEngineCanReturnMultipleTypes' test --no-transfer-progress ;;
  keyword) exec mvn -B -Dtest=KeywordEngineTests test --no-transfer-progress ;;
  reference-check) exec mvn -B '-Dtest=EngineContractSmokeTests#referenceCheckEngineReturnsIdentifiersWithoutClaimingTheyAreVerified' test --no-transfer-progress ;;
  verification-action) exec mvn -B '-Dtest=EngineContractSmokeTests#verificationActionEnginePreparesHumanGuidanceWithoutAutomaticSubmission' test --no-transfer-progress ;;
  core-optimization) exec mvn -B '-Dtest=EngineContractSmokeTests#coreOptimizationEngineDetectsUnexpectedPackageOtpScenario' test --no-transfer-progress ;;
  risk) exec mvn -B -Dtest=RiskEngineTests test --no-transfer-progress ;;
  routing) exec mvn -B -Dtest=RoutingEngineTests test --no-transfer-progress ;;
  integration-integrity) exec mvn -B -Dtest=IntegrationIntegrityEngineTests test --no-transfer-progress ;;
  -h|--help) usage ;;
  *) usage >&2; exit 64 ;;
esac
