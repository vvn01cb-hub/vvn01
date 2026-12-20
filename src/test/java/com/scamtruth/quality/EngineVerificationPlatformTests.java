package com.scamtruth.quality;

import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.fact.FactExtractionEngine;
import com.scamtruth.integration.IntegrationIntegrityEngine;
import com.scamtruth.keyword.KeywordEngine;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.risk.RiskEngine;
import com.scamtruth.routing.RoutingEngine;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.verification.VerificationActionEngine;
import com.scamtruth.judge.JudgeEngine;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test-platform control plane: proves that every registered VVN01 engine has
 * a concrete implementation and an explicit, non-empty test-suite mapping.
 * Functional assertions remain in the mapped engine/pipeline suites.
 */
class EngineVerificationPlatformTests {

    private enum Coverage { DIRECT, INDIRECT }

    private record EngineSpec(String id, Class<?> implementation,
                              List<Class<?>> suites, Coverage coverage) {}

    private static final List<EngineSpec> ENGINES = List.of(
        new EngineSpec("five-evidence", FiveEvidenceEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("three-lens", ThreeLensEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("scam-dna", ScamDnaEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("fact-extraction", FactExtractionEngine.class, List.of(com.scamtruth.FactExtractionEngineTests.class), Coverage.DIRECT),
        new EngineSpec("counter-evidence", CounterEvidenceEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("unknown", UnknownEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("confidence", ConfidenceEngine.class, List.of(com.scamtruth.ConfidenceEngineTests.class), Coverage.DIRECT),
        new EngineSpec("judge", JudgeEngine.class, List.of(com.scamtruth.JudgmentPipelineTests.class), Coverage.INDIRECT),
        new EngineSpec("attack-chain", AttackChainEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("money-flow", MoneyFlowEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("scam-type", ScamTypeEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("keyword", KeywordEngine.class, List.of(com.scamtruth.KeywordEngineTests.class), Coverage.DIRECT),
        new EngineSpec("reference-check", ReferenceCheckEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("verification-action", VerificationActionEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("core-optimization", CoreOptimizationEngine.class, List.of(com.scamtruth.EngineContractSmokeTests.class), Coverage.DIRECT),
        new EngineSpec("risk", RiskEngine.class, List.of(com.scamtruth.RiskEngineTests.class), Coverage.DIRECT),
        new EngineSpec("routing", RoutingEngine.class, List.of(com.scamtruth.RoutingEngineTests.class), Coverage.DIRECT),
        new EngineSpec("integration-integrity", IntegrationIntegrityEngine.class, List.of(com.scamtruth.integration.IntegrationIntegrityEngineTests.class), Coverage.DIRECT)
    );

    @TestFactory
    Stream<DynamicTest> everyRegisteredEngineHasAConcreteImplementationAndActiveTestSuite() {
        return ENGINES.stream().map(spec -> DynamicTest.dynamicTest(spec.id(), () -> {
            assertThat(spec.implementation().isInterface()).as("implementation must be a class").isFalse();
            assertThat(Modifier.isAbstract(spec.implementation().getModifiers()))
                .as("implementation must not be abstract").isFalse();

            long publicBehaviorMethods = Stream.of(spec.implementation().getDeclaredMethods())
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
        assertThat(ENGINES.stream().map(spec -> spec.implementation().getSimpleName()).distinct().count()).isEqualTo(18);
    }

    @Test
    void policyBlockedAcceptanceTestsAreCountedAndNeverReportedAsPassed() {
        long v24Disabled = disabledTestCount(com.scamtruth.DecisionIntegrityAcceptanceTests.class);
        long v26Disabled = disabledTestCount(com.scamtruth.ConfidenceEngineTests.class);

        assertThat(v24Disabled).as("V-24 disabled acceptance cases remain visible").isEqualTo(3);
        assertThat(v26Disabled).as("V-26 disabled acceptance case remains visible").isEqualTo(1);
    }

    @Test
    void judgeEngineCoverageIsExplicitlyIndirectUntilDedicatedTestsExist() {
        var judge = ENGINES.stream().filter(spec -> spec.id().equals("judge")).findFirst().orElseThrow();
        assertThat(judge.coverage()).isEqualTo(Coverage.INDIRECT);
        assertThat(judge.suites()).containsExactly(com.scamtruth.JudgmentPipelineTests.class);
    }

    private static long activeTestCount(Class<?> suite) {
        if (suite.isAnnotationPresent(Disabled.class)) return 0;
        return Stream.of(suite.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> !method.isAnnotationPresent(Disabled.class))
            .count();
    }

    private static long disabledTestCount(Class<?> suite) {
        return Stream.of(suite.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(Test.class))
            .filter(method -> method.isAnnotationPresent(Disabled.class))
            .count();
    }
}
