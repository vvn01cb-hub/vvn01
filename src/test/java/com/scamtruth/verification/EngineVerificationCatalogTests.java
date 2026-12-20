package com.scamtruth.verification;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** ESIVS registry gate: every engine must resolve to a concrete implementation and a named active behavior test. */
class EngineVerificationCatalogTests {
    private enum Coverage { DIRECT, INDIRECT }
    private record TestRef(String className, String methodName) {}
    private record EngineSpec(String id, String implementation, TestRef behaviorTest, Coverage coverage) {}

    private static final List<EngineSpec> ENGINES = List.of(
        new EngineSpec("five-evidence", "com.scamtruth.evidence.FiveEvidenceEngine", test("com.scamtruth.EngineContractSmokeTests", "fiveEvidenceEngineProducesAllFiveEvidenceGroups"), Coverage.DIRECT),
        new EngineSpec("three-lens", "com.scamtruth.lens.ThreeLensEngine", test("com.scamtruth.EngineContractSmokeTests", "threeLensEngineReturnsIndependentLensSignals"), Coverage.DIRECT),
        new EngineSpec("scam-dna", "com.scamtruth.dna.ScamDnaEngine", test("com.scamtruth.EngineContractSmokeTests", "scamDnaEngineExtractsSixStructuralSignals"), Coverage.DIRECT),
        new EngineSpec("fact-extraction", "com.scamtruth.fact.FactExtractionEngine", test("com.scamtruth.FactExtractionEngineTests", "extractsSpeakerContextAndAction"), Coverage.DIRECT),
        new EngineSpec("counter-evidence", "com.scamtruth.evidence.CounterEvidenceEngine", test("com.scamtruth.EngineContractSmokeTests", "counterEvidenceDoesNotTreatOfficialSelfClaimAsIndependentVerification"), Coverage.DIRECT),
        new EngineSpec("unknown", "com.scamtruth.unknown.UnknownEngine", test("com.scamtruth.EngineContractSmokeTests", "unknownEngineKeepsSourceAndNoticeUnknownsVisible"), Coverage.DIRECT),
        new EngineSpec("confidence", "com.scamtruth.confidence.ConfidenceEngine", test("com.scamtruth.ConfidenceEngineTests", "startsAtNeutralConfidenceWhenEvidenceIsEmpty"), Coverage.DIRECT),
        new EngineSpec("judge", "com.scamtruth.judge.JudgeEngine", test("com.scamtruth.JudgmentPipelineTests", "shouldExecuteCompleteJudgmentPipeline"), Coverage.INDIRECT),
        new EngineSpec("attack-chain", "com.scamtruth.attackchain.AttackChainEngine", test("com.scamtruth.EngineContractSmokeTests", "attackChainEngineBuildsOrderedStagesFromDnaSignals"), Coverage.DIRECT),
        new EngineSpec("money-flow", "com.scamtruth.moneyflow.MoneyFlowEngine", test("com.scamtruth.EngineContractSmokeTests", "moneyFlowEngineSeparatesPaymentFeeAndWithdrawalStages"), Coverage.DIRECT),
        new EngineSpec("scam-type", "com.scamtruth.scamtype.ScamTypeEngine", test("com.scamtruth.EngineContractSmokeTests", "scamTypeEngineCanReturnMultipleTypes"), Coverage.DIRECT),
        new EngineSpec("keyword", "com.scamtruth.keyword.KeywordEngine", test("com.scamtruth.KeywordEngineTests", "detectsNormalizedFullWidthAndSpacing"), Coverage.DIRECT),
        new EngineSpec("reference-check", "com.scamtruth.reference.ReferenceCheckEngine", test("com.scamtruth.EngineContractSmokeTests", "referenceCheckEngineReturnsIdentifiersWithoutClaimingTheyAreVerified"), Coverage.DIRECT),
        new EngineSpec("verification-action", "com.scamtruth.verification.VerificationActionEngine", test("com.scamtruth.EngineContractSmokeTests", "verificationActionEnginePreparesHumanGuidanceWithoutAutomaticSubmission"), Coverage.DIRECT),
        new EngineSpec("core-optimization", "com.scamtruth.core.CoreOptimizationEngine", test("com.scamtruth.EngineContractSmokeTests", "coreOptimizationEngineDetectsUnexpectedPackageOtpScenario"), Coverage.DIRECT),
        new EngineSpec("risk", "com.scamtruth.risk.RiskEngine", test("com.scamtruth.RiskEngineTests", "appliesSignalWeightsAndCapsScoreAtOneHundred"), Coverage.DIRECT),
        new EngineSpec("routing", "com.scamtruth.routing.RoutingEngine", test("com.scamtruth.RoutingEngineTests", "routesCriticalAndHighRiskToHumanFirst"), Coverage.DIRECT),
        new EngineSpec("integration-integrity", "com.scamtruth.integration.IntegrationIntegrityEngine", test("com.scamtruth.integration.IntegrationIntegrityEngineTests", "acceptsCanonicalInputWithCompleteIdentityAndTraceFields"), Coverage.DIRECT)
    );

    private static TestRef test(String className, String methodName) { return new TestRef(className, methodName); }

    @TestFactory
    Stream<DynamicTest> everyEngineHasConcreteSourceAndNamedActiveBehaviorTest() {
        return ENGINES.stream().map(spec -> DynamicTest.dynamicTest(spec.id(), () -> {
            Class<?> implementation = load(spec.implementation());
            assertThat(implementation.isInterface()).as("implementation must be a class").isFalse();
            assertThat(Modifier.isAbstract(implementation.getModifiers())).as("implementation must be concrete").isFalse();
            long publicMethods = Stream.of(implementation.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .filter(method -> !method.isSynthetic() && !method.isBridge()).count();
            assertThat(publicMethods).as("public behavior methods").isPositive();

            var testClass = load(spec.behaviorTest().className());
            var method = testClass.getDeclaredMethod(spec.behaviorTest().methodName());
            assertThat(method.isAnnotationPresent(Test.class)).as("mapped behavior must be a JUnit @Test").isTrue();
            assertThat(method.isAnnotationPresent(Disabled.class)).as("disabled tests cannot count as coverage").isFalse();
            assertThat(spec.coverage()).isNotNull();
        }));
    }

    @Test
    void registryHasExactlyEighteenUniqueEngineIdsAndImplementations() {
        assertThat(ENGINES).hasSize(18);
        assertThat(ENGINES.stream().map(EngineSpec::id).distinct().count()).isEqualTo(18);
        assertThat(ENGINES.stream().map(EngineSpec::implementation).distinct().count()).isEqualTo(18);
    }

    @Test
    void decisionAcceptanceSuitesAreActiveAndNotDisabled() {
        assertThat(testCount("com.scamtruth.DecisionIntegrityAcceptanceTests")).isEqualTo(4);
        assertThat(testCount("com.scamtruth.ConfidenceEngineTests")).isEqualTo(7);
        assertThat(disabledTestCount("com.scamtruth.DecisionIntegrityAcceptanceTests")).isZero();
        assertThat(disabledTestCount("com.scamtruth.ConfidenceEngineTests")).isZero();
    }

    @Test
    void judgeEngineRemainsExplicitlyIndirectUntilItsOwnDirectSuiteExists() {
        var judge = ENGINES.stream().filter(spec -> spec.id().equals("judge")).findFirst().orElseThrow();
        assertThat(judge.coverage()).isEqualTo(Coverage.INDIRECT);
        assertThat(judge.behaviorTest().className()).isEqualTo("com.scamtruth.JudgmentPipelineTests");
    }

    private static Class<?> load(String className) {
        try { return Class.forName(className); }
        catch (ClassNotFoundException ex) { throw new AssertionError("Missing registered class: " + className, ex); }
    }

    private static long testCount(String className) {
        return Stream.of(load(className).getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class)).count();
    }

    private static long disabledTestCount(String className) {
        return Stream.of(load(className).getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> method.isAnnotationPresent(Disabled.class)).count();
    }
}
