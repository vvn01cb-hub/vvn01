package com.scamtruth.verification;

import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.cargo.CargoAiGateway;
import com.scamtruth.collector.EvidenceCollector;
import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.fact.FactExtractionEngine;
import com.scamtruth.input.InputCenter;
import com.scamtruth.integration.IntegrationIntegrityEngine;
import com.scamtruth.integration.IntegrationLedgerService;
import com.scamtruth.judge.JudgeEngine;
import com.scamtruth.keyword.KeywordEngine;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.pipeline.JudgmentPipeline;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.result.ResultGenerator;
import com.scamtruth.risk.RiskEngine;
import com.scamtruth.routing.RoutingEngine;
import com.scamtruth.safety.SafetyGateway;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.security.ExternalDataEgressPolicy;
import com.scamtruth.security.SensitiveInputMaskingService;
import com.scamtruth.terminal.TerminalIngressService;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.verification.VerificationActionEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ESIVS: independent acceptance runner for component presence, isolated
 * repeatability, and linked end-to-end pipeline execution.
 *
 * This suite is deliberately test-scope only: it cannot mutate production
 * rules, production data, or external endpoints.
 */
@SpringBootTest
class EngineVerificationSystemTests {

    private static final int ISOLATED_REPEAT_COUNT = 250;
    private static final int PIPELINE_REPEAT_COUNT = 100;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private JudgmentPipeline judgmentPipeline;

    @Autowired
    private CoreOptimizationEngine coreOptimizationEngine;

    @Autowired
    private FactExtractionEngine factExtractionEngine;

    @Autowired
    private EvidenceCollector evidenceCollector;

    @Autowired
    private FiveEvidenceEngine fiveEvidenceEngine;

    @Autowired
    private CounterEvidenceEngine counterEvidenceEngine;

    @Autowired
    private ThreeLensEngine threeLensEngine;

    @Autowired
    private ScamDnaEngine scamDnaEngine;

    @Autowired
    private AttackChainEngine attackChainEngine;

    @Autowired
    private MoneyFlowEngine moneyFlowEngine;

    @Autowired
    private ScamTypeEngine scamTypeEngine;

    @Autowired
    private ReferenceCheckEngine referenceCheckEngine;

    @Autowired
    private RiskEngine riskEngine;

    @Autowired
    private ConfidenceEngine confidenceEngine;

    @Autowired
    private RoutingEngine routingEngine;

    @Autowired
    private JudgeEngine judgeEngine;

    @Autowired
    private UnknownEngine unknownEngine;

    @Autowired
    private VerificationActionEngine verificationActionEngine;

    @Autowired
    private SafetyGateway safetyGateway;

    @Autowired
    private ResultGenerator resultGenerator;

    @Autowired
    private InputCenter inputCenter;

    @Autowired
    private SensitiveInputMaskingService maskingService;

    @Autowired
    private ExternalDataEgressPolicy egressPolicy;

    @Autowired
    private IntegrationIntegrityEngine integrityEngine;

    @Autowired
    private IntegrationLedgerService integrationLedgerService;

    @Autowired
    private TerminalIngressService terminalIngressService;

    @Autowired
    private CargoAiGateway cargoAiGateway;

    @Test
    void requiredEngineAndSystemComponentsMustExistAsRealSpringBeans() {
        Class<?>[] required = {
            CoreOptimizationEngine.class, FactExtractionEngine.class, EvidenceCollector.class,
            FiveEvidenceEngine.class, CounterEvidenceEngine.class, ThreeLensEngine.class,
            ScamDnaEngine.class, AttackChainEngine.class, MoneyFlowEngine.class,
            ScamTypeEngine.class, ReferenceCheckEngine.class, RiskEngine.class,
            ConfidenceEngine.class, RoutingEngine.class, JudgeEngine.class, UnknownEngine.class,
            VerificationActionEngine.class, SafetyGateway.class, ResultGenerator.class,
            JudgmentPipeline.class, InputCenter.class, SensitiveInputMaskingService.class,
            ExternalDataEgressPolicy.class, IntegrationIntegrityEngine.class,
            IntegrationLedgerService.class, TerminalIngressService.class
        };

        for (Class<?> component : required) {
            assertThat(applicationContext.getBean(component))
                .as("Required component must be registered and constructible: %s", component.getName())
                .isNotNull();
        }
        assertThat(cargoAiGateway).isNotNull();
    }

    @Test
    void isolatedEnginesMustRemainCallableAcrossRepeatedRuns() {
        String message = "銀行客服通知帳戶異常，要求立即點擊連結、提供驗證碼並轉帳，且不要告訴別人。";
        for (int i = 0; i < ISOLATED_REPEAT_COUNT; i++) {
            String caseId = "ESIVS-ISOLATED-" + i;
            var core = coreOptimizationEngine.optimize(caseId, message);
            var facts = factExtractionEngine.extract(message);
            var collected = evidenceCollector.collect(message);
            var five = fiveEvidenceEngine.analyze(message, core, facts);
            var counter = counterEvidenceEngine.analyze(message);
            var lens = threeLensEngine.analyze(message);
            var dna = scamDnaEngine.analyze(message);
            var chain = attackChainEngine.analyze(dna);
            var money = moneyFlowEngine.analyze(message);
            var types = scamTypeEngine.classify(message);
            var references = referenceCheckEngine.check(collected);
            var unknowns = unknownEngine.analyze(message);
            var verification = verificationActionEngine.plan(message, "HIGH");
            var safety = safetyGateway.create("HIGH");

            assertThat(core.ready()).isTrue();
            assertThat(facts.facts()).isNotEmpty();
            assertThat(five.fact()).isNotEmpty();
            assertThat(five.source()).isNotEmpty();
            assertThat(five.logic()).isNotEmpty();
            assertThat(five.psychology()).isNotEmpty();
            assertThat(five.counterEvidence()).isNotEmpty();
            assertThat(counter).isNotNull();
            assertThat(lens).isNotNull();
            assertThat(dna).isNotNull();
            assertThat(chain).isNotNull();
            assertThat(money).isNotNull();
            assertThat(types).isNotNull();
            assertThat(references).isNotNull();
            assertThat(unknowns.unknowns()).isNotEmpty();
            assertThat(verification.actions()).isNotEmpty();
            assertThat(safety.phone()).isEqualTo("165");
        }
    }

    @Test
    void completeLinkedEnginePipelineMustRemainConsistentUnderRepeatedRuns() {
        String message = "銀行客服說帳戶違法，要求立即點擊連結登入並轉帳，而且不要告訴別人。";
        for (int i = 0; i < PIPELINE_REPEAT_COUNT; i++) {
            var result = judgmentPipeline.analyze("ESIVS-PIPELINE-" + i, message);

            assertThat(result).isNotNull();
            assertThat(result.decision()).isNotNull();
            assertThat(result.fiveEvidence()).isNotNull();
            assertThat(result.threeLens()).isNotNull();
            assertThat(result.scamDna()).isNotNull();
            assertThat(result.attackChain()).isNotNull();
            assertThat(result.moneyFlow()).isNotNull();
            assertThat(result.scamTypes()).isNotNull();
            assertThat(result.unknowns()).isNotNull();
            assertThat(result.verificationPlan()).isNotNull();
            assertThat(result.evidencePack()).isNotNull();
            assertThat(result.evidencePack().riskScore()).isEqualTo(result.decision().riskScore());
            assertThat(result.evidencePack().confidenceScore()).isEqualTo(result.decision().confidenceScore());
            assertThat(result.decision().routing()).isEqualTo("HUMAN_FIRST");
        }
    }

    @Test
    void linkedPipelineRemainsConsistentUnderConcurrentExecution() throws Exception {
        var executor = Executors.newFixedThreadPool(8);
        try {
            var tasks = java.util.stream.IntStream.range(0, 8)
                .mapToObj(worker -> (Callable<Integer>) () -> {
                    int completed = 0;
                    for (int iteration = 0; iteration < 25; iteration++) {
                        var result = judgmentPipeline.analyze(
                            "ESIVS-CONCURRENT-" + worker + "-" + iteration,
                            "銀行客服通知帳戶異常，要求立即點擊連結、提供驗證碼並轉帳，且不要告訴別人。"
                        );
                        if (result == null || result.decision() == null
                            || result.fiveEvidence() == null || result.evidencePack() == null
                            || !result.decision().routing().equals("HUMAN_FIRST")
                            || result.evidencePack().riskScore() != result.decision().riskScore()
                            || result.evidencePack().confidenceScore() != result.decision().confidenceScore()) {
                            throw new AssertionError("Concurrent pipeline contract mismatch for worker " + worker);
                        }
                        completed++;
                    }
                    return completed;
                }).toList();

            var results = executor.invokeAll(tasks, 60, TimeUnit.SECONDS);
            assertThat(results).hasSize(8);
            for (var result : results) {
                assertThat(result.isCancelled()).isFalse();
                assertThat(result.get()).isEqualTo(25);
            }
        } finally {
            executor.shutdownNow();
            assertThat(executor.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
        }
    }

    @Test
    void deterministicRoutingAndRiskBoundariesMustNotReturnInvalidValues() {
        for (int score = 0; score <= 100; score++) {
            String level = score >= 70 ? "CRITICAL" : score >= 45 ? "HIGH" : score >= 20 ? "MEDIUM" : "LOW";
            String route = routingEngine.route(level);
            assertThat(route).isIn("AUTO", "HUMAN_REVIEW", "HUMAN_FIRST");
        }
        assertThat(routingEngine.route(null)).isEqualTo("HUMAN_FIRST");
        assertThat(routingEngine.route("UNRECOGNIZED")).isEqualTo("HUMAN_FIRST");
    }
}
