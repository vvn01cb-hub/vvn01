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
                              List<String> suites, Coverage coverage) {}

    private static final List<EngineSpec> ENGINES = List.of(
        new EngineSpec("five-evidence", "com.scamtruth.evidence.FiveEvidenceEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("three-lens", "com.scamtruth.lens.ThreeLensEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("scam-dna", "com.scamtruth.dna.ScamDnaEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("fact-extraction", "com.scamtruth.fact.FactExtractionEngine", List.of("com.scamtruth.FactExtractionEngineTests"), Coverage.DIRECT),
        new EngineSpec("counter-evidence", "com.scamtruth.evidence.CounterEvidenceEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("unknown", "com.scamtruth.unknown.UnknownEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("confidence", "com.scamtruth.confidence.ConfidenceEngine", List.of("com.scamtruth.ConfidenceEngineTests"), Coverage.DIRECT),
        new EngineSpec("judge", "com.scamtruth.judge.JudgeEngine", List.of("com.scamtruth.JudgmentPipelineTests"), Coverage.INDIRECT),
        new EngineSpec("attack-chain", "com.scamtruth.attackchain.AttackChainEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("money-flow", "com.scamtruth.moneyflow.MoneyFlowEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("scam-type", "com.scamtruth.scamtype.ScamTypeEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("keyword", "com.scamtruth.keyword.KeywordEngine", List.of("com.scamtruth.KeywordEngineTests"), Coverage.DIRECT),
        new EngineSpec("reference-check", "com.scamtruth.reference.ReferenceCheckEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("verification-action", "com.scamtruth.verification.VerificationActionEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("core-optimization", "com.scamtruth.core.CoreOptimizationEngine", List.of("com.scamtruth.EngineContractSmokeTests"), Coverage.DIRECT),
        new EngineSpec("risk", "com.scamtruth.risk.RiskEngine", List.of("com.scamtruth.RiskEngineTests"), Coverage.DIRECT),
        new EngineSpec("routing", "com.scamtruth.routing.RoutingEngine", List.of("com.scamtruth.RoutingEngineTests"), Coverage.DIRECT),
        new EngineSpec("integration-integrity", "com.scamtruth.integration.IntegrationIntegrityEngine", List.of("com.scamtruth.integration.IntegrationIntegrityEngineTests"), Coverage.DIRECT)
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

            long activeTests = spec.suites().stream().mapToLong(EngineVerificationPlatformTests::activeTestCount).sum();
            assertThat(activeTests).as("mapped suites must contain active @Test methods").isPositive();
            assertThat(spec.coverage()).isNotNull();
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
    void judgeEngineCoverageIsExplicitlyIndirectUntilDedicatedTestsExist() {
        var judge = ENGINES.stream().filter(spec -> spec.id().equals("judge")).findFirst().orElseThrow();
        assertThat(judge.coverage()).isEqualTo(Coverage.INDIRECT);
        assertThat(judge.suites()).containsExactly("com.scamtruth.JudgmentPipelineTests");
    }

    private static Class<?> load(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new AssertionError("Registered implementation/test suite is missing: " + className, ex);
        }
    }

    private static long activeTestCount(String className) {
        Class<?> suite = load(className);
        if (suite.isAnnotationPresent(Disabled.class)) return 0;
        return Stream.of(suite.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> !method.isAnnotationPresent(Disabled.class))
            .count();
    }

    private static long disabledTestCount(String className) {
        Class<?> suite = load(className);
        return Stream.of(suite.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> method.isAnnotationPresent(Disabled.class))
            .count();
    }
}
