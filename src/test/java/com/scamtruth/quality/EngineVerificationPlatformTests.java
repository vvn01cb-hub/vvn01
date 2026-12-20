package com.scamtruth.quality;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test-platform control plane: proves every registered VVN01 engine has a
 * concrete implementation and an explicit, non-empty test-suite mapping.
 * Class-name reflection preserves package-private test encapsulation.
 */
class EngineVerificationPlatformTests {

    private enum Coverage { DIRECT, INDIRECT }

    private record EngineSpec(String id, String implementation,
                              String suite, String testMethod, Coverage coverage) {}

    private static final List<EngineSpec> ENGINES = List.of(
        new EngineSpec("five-evidence", "com.scamtruth.evidence.FiveEvidenceEngine", "com.scamtruth.EngineContractSmokeTests", "fiveEvidenceEngineProducesAllFiveEvidenceGroups", Coverage.DIRECT),
        new EngineSpec("three-lens", "com.scamtruth.lens.ThreeLensEngine", "com.scamtruth.EngineContractSmokeTests", "threeLensEngineReturnsIndependentLensSignals", Coverage.DIRECT),
        new EngineSpec("scam-dna", "com.scamtruth.dna.ScamDnaEngine", "com.scamtruth.EngineContractSmokeTests", "scamDnaEngineExtractsSixStructuralSignals", Coverage.DIRECT),
        new EngineSpec("fact-extraction", "com.scamtruth.fact.FactExtractionEngine", "com.scamtruth.FactExtractionEngineTests", "extractsSpeakerContextAndAction", Coverage.DIRECT),
        new EngineSpec("counter-evidence", "com.scamtruth.evidence.CounterEvidenceEngine", "com.scamtruth.EngineContractSmokeTests", "counterEvidenceDoesNotTreatOfficialSelfClaimAsIndependentVerification", Coverage.DIRECT),
        new EngineSpec("unknown", "com.scamtruth.unknown.UnknownEngine", "com.scamtruth.EngineContractSmokeTests", "unknownEngineKeepsSourceAndNoticeUnknownsVisible", Coverage.DIRECT),
        new EngineSpec("confidence", "com.scamtruth.confidence.ConfidenceEngine", "com.scamtruth.ConfidenceEngineTests", "startsAtNeutralConfidenceWhenEvidenceIsEmpty", Coverage.DIRECT),
        new EngineSpec("judge", "com.scamtruth.judge.JudgeEngine", "com.scamtruth.EngineContractSmokeTests", "judgeEngineProducesDecisionFromAnExplicitEvidenceMatrix", Coverage.DIRECT),
        new EngineSpec("attack-chain", "com.scamtruth.attackchain.AttackChainEngine", "com.scamtruth.EngineContractSmokeTests", "attackChainEngineBuildsOrderedStagesFromDnaSignals", Coverage.DIRECT),
        new EngineSpec("money-flow", "com.scamtruth.moneyflow.MoneyFlowEngine", "com.scamtruth.EngineContractSmokeTests", "moneyFlowEngineSeparatesPaymentFeeAndWithdrawalStages", Coverage.DIRECT),
        new EngineSpec("scam-type", "com.scamtruth.scamtype.ScamTypeEngine", "com.scamtruth.EngineContractSmokeTests", "scamTypeEngineCanReturnMultipleTypes", Coverage.DIRECT),
        new EngineSpec("keyword", "com.scamtruth.keyword.KeywordEngine", "com.scamtruth.KeywordEngineTests", "detectsNormalizedFullWidthAndSpacing", Coverage.DIRECT),
        new EngineSpec("reference-check", "com.scamtruth.reference.ReferenceCheckEngine", "com.scamtruth.EngineContractSmokeTests", "referenceCheckEngineReturnsIdentifiersWithoutClaimingTheyAreVerified", Coverage.DIRECT),
        new EngineSpec("verification-action", "com.scamtruth.verification.VerificationActionEngine", "com.scamtruth.EngineContractSmokeTests", "verificationActionEnginePreparesHumanGuidanceWithoutAutomaticSubmission", Coverage.DIRECT),
        new EngineSpec("core-optimization", "com.scamtruth.core.CoreOptimizationEngine", "com.scamtruth.EngineContractSmokeTests", "coreOptimizationEngineDetectsUnexpectedPackageOtpScenario", Coverage.DIRECT),
        new EngineSpec("risk", "com.scamtruth.risk.RiskEngine", "com.scamtruth.RiskEngineTests", "appliesSignalWeightsAndCapsScoreAtOneHundred", Coverage.DIRECT),
        new EngineSpec("routing", "com.scamtruth.routing.RoutingEngine", "com.scamtruth.RoutingEngineTests", "failsClosedForNullOrUnknownRiskLevels", Coverage.DIRECT),
        new EngineSpec("integration-integrity", "com.scamtruth.integration.IntegrationIntegrityEngine", "com.scamtruth.integration.IntegrationIntegrityEngineTests", "acceptsCanonicalInputWithCompleteIdentityAndTraceFields", Coverage.DIRECT)
    );

    @TestFactory
    Stream<DynamicTest> everyRegisteredEngineHasAConcreteImplementationAndActiveTestSuite() {
        return ENGINES.stream().map(spec -> DynamicTest.dynamicTest(spec.id(), () -> {
            Class<?> implementation = load(spec.implementation());
            assertThat(implementation.isInterface()).as("implementation must be a class").isFalse();
            assertThat(Modifier.isAbstract(implementation.getModifiers()))
                .as("implementation must not be abstract").isFalse();

            long publicBehaviorMethods = Stream.of(implementation.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .filter(method -> !method.isSynthetic() && !method.isBridge())
                .count();
            assertThat(publicBehaviorMethods).as("concrete public behavior methods").isPositive();

            Class<?> suite = load(spec.suite());
            assertThat(suite.isAnnotationPresent(Disabled.class))
                .as("mapped suite must not be disabled").isFalse();
            var testMethod = Stream.of(suite.getDeclaredMethods())
                .filter(method -> method.getName().equals(spec.testMethod()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Mapped test method is missing: " + spec.suite() + "#" + spec.testMethod()));
            assertThat(testMethod.isAnnotationPresent(Test.class))
                .as("mapped method must be an executable JUnit @Test").isTrue();
            assertThat(testMethod.isAnnotationPresent(Disabled.class))
                .as("mapped test must not be disabled").isFalse();
            assertThat(spec.coverage()).isEqualTo(Coverage.DIRECT);
        }));
    }

    @Test
    void registryHasExactlyEighteenUniqueEngineIds() {
        assertThat(ENGINES).hasSize(18);
        assertThat(ENGINES.stream().map(EngineSpec::id).distinct().count()).isEqualTo(18);
        assertThat(ENGINES.stream().map(EngineSpec::implementation).distinct().count()).isEqualTo(18);
    }

    @Test
    void policyBlockedAcceptanceTestsAreCountedAndNeverReportedAsPassed() {
        long v24Disabled = disabledTestCount("com.scamtruth.DecisionIntegrityAcceptanceTests");
        long v26Disabled = disabledTestCount("com.scamtruth.ConfidenceEngineTests");

        assertThat(v24Disabled).as("V-24 disabled acceptance cases remain visible").isEqualTo(3);
        assertThat(v26Disabled).as("V-26 disabled acceptance case remains visible").isEqualTo(1);
    }

    @Test
    void everyEngineHasAUniqueDirectExecutableTestBinding() {
        assertThat(ENGINES.stream().map(spec -> spec.suite() + "#" + spec.testMethod()).distinct().count())
            .isEqualTo(ENGINES.size());
        assertThat(ENGINES).allMatch(spec -> spec.coverage() == Coverage.DIRECT);
    }

    private static Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new AssertionError("Registered implementation/test suite is missing: " + className, ex);
        }
    }

    private static long disabledTestCount(String className) {
        Class<?> suite = load(className);
        return Stream.of(suite.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> method.isAnnotationPresent(Disabled.class))
            .count();
    }
}
