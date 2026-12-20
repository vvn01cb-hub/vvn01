package com.scamtruth;

import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.cargo.CargoAiGateway;
import com.scamtruth.cargo.NoopCargoAiGateway;
import com.scamtruth.fact.FactExtractionEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.collector.EvidenceCollector;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.judge.JudgeEngine;
import com.scamtruth.keyword.KeywordEngine;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.pipeline.JudgmentPipeline;
import com.scamtruth.result.ResultGenerator;
import com.scamtruth.risk.RiskEngine;
import com.scamtruth.routing.RoutingEngine;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.verification.VerificationActionEngine;
import com.scamtruth.safety.SafetyGateway;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JudgmentPipelineTests {
    private JudgmentPipeline pipeline() {
        return pipeline(new NoopCargoAiGateway());
    }

    private JudgmentPipeline pipeline(CargoAiGateway gateway) {
        var confidence = new ConfidenceEngine();
        var routing = new RoutingEngine();
        return new JudgmentPipeline(
            new CoreOptimizationEngine(),
            new FiveEvidenceEngine(),
            new CounterEvidenceEngine(),
            new ThreeLensEngine(),
            new ScamDnaEngine(),
            new AttackChainEngine(),
            new MoneyFlowEngine(),
            new ScamTypeEngine(),
            new EvidenceCollector(),
            new ReferenceCheckEngine(),
            new RiskEngine(),
            new JudgeEngine(routing, confidence),
            new ResultGenerator(),
            new KeywordEngine(new com.scamtruth.keyword.KeywordNormalizer(), new com.scamtruth.keyword.KeywordDictionary()),
            new UnknownEngine(), new VerificationActionEngine(), new SafetyGateway(),
            gateway, new FactExtractionEngine()
        );
    }

    @Test
    void shouldExecuteCompleteJudgmentPipeline() {
        var result = pipeline().analyze(
            "銀行客服說帳戶違法，要求立即點擊連結登入並轉帳，而且不要告訴別人。"
        );

        assertThat(result).isNotNull();
        assertThat(result.decision()).isNotNull();
        assertThat(result.decision().riskScore()).isGreaterThan(0);
        assertThat(result.decision().routing()).isEqualTo("HUMAN_FIRST");
        assertThat(result.attackChain().strongChain()).isTrue();
        assertThat(result.moneyFlow().moneyInvolved()).isTrue();
        assertThat(result.scamTypes().types()).isNotEmpty();
        assertThat(result.safetyGateway().phone()).isEqualTo("165");
        assertThat(result.evidencePack()).isNotNull();
        assertThat(result.evidencePack().caseId()).isEqualTo(result.caseId());
        assertThat(result.evidencePack().originalMessage()).isEqualTo(result.originalText());
        assertThat(result.evidencePack().fiveEvidence()).isEqualTo(result.fiveEvidence());
        assertThat(result.evidencePack().threeLens()).isEqualTo(result.threeLens());
        assertThat(result.evidencePack().scamDna()).isEqualTo(result.scamDna());
        assertThat(result.evidencePack().attackChain()).isEqualTo(result.attackChain());
        assertThat(result.evidencePack().counterEvidence()).isNotNull();
        assertThat(result.evidencePack().unknowns()).isEqualTo(result.unknowns());
        assertThat(result.evidencePack().riskScore()).isEqualTo(result.decision().riskScore());
        assertThat(result.evidencePack().confidenceScore()).isEqualTo(result.decision().confidenceScore());
        assertThat(result.evidencePack().verificationPlan()).isEqualTo(result.verificationPlan());
        assertThat(result.evidencePack().safetyGateway()).isEqualTo(result.safetyGateway());
        assertThat(result.evidencePack().report165().officialChannel()).contains("165.npa.gov.tw");
        assertThat(result.evidencePack().report165().userConfirmationRequired()).contains("不自動送出");
    }

    @Test
    void shouldDetectUnknownOtpPackageAsCoreScenario() {
        var result = pipeline().analyze("物流通知：您有一個包裹，請提供驗證碼 123456 給客服完成領取。");

        assertThat(result.coreOptimization().ready()).isTrue();
        assertThat(result.coreOptimization().otpDetected()).isTrue();
        assertThat(result.coreOptimization().packageDetected()).isTrue();
        assertThat(result.coreOptimization().unexpectedOtpPackage()).isTrue();
        assertThat(result.coreOptimization().otpRequested()).isTrue();
        assertThat(result.coreOptimization().riskBoost()).isGreaterThanOrEqualTo(20);
        assertThat(result.evidencePack().coreOptimization()).isEqualTo(result.coreOptimization());
        assertThat(result.verificationPlan().actions()).anyMatch(x -> x.contains("OTP"));
    }

    @Test
    void seoKeywordsMustNotChangeJudgment() {
        String text = "銀行客服說帳戶違法，要求立即點擊連結登入並轉帳，而且不要告訴別人。";
        var p = pipeline();

        var normal = p.analyze(text, List.of());
        var seoNoise = p.analyze(text,
            new KeywordEngine(new com.scamtruth.keyword.KeywordNormalizer(), new com.scamtruth.keyword.KeywordDictionary()).match("免費 獲利 優惠 中獎"));

        assertThat(seoNoise.decision()).isEqualTo(normal.decision());
        assertThat(seoNoise.keywordMatches()).isNotEqualTo(normal.keywordMatches());
    }

    @Test
    void seoMetadataMustNotAffectRiskScore() {
        String text = "銀行客服說帳戶違法，要求立即點擊連結登入並轉帳，而且不要告訴別人。";
        var p = pipeline();

        var a = p.analyze(text, List.of());
        var b = p.analyze(text, new KeywordEngine(new com.scamtruth.keyword.KeywordNormalizer(), new com.scamtruth.keyword.KeywordDictionary()).match("免費 獲利 優惠 中獎"));

        assertThat(b.decision().riskScore()).isEqualTo(a.decision().riskScore());
        assertThat(b.decision().riskLevel()).isEqualTo(a.decision().riskLevel());
        assertThat(b.decision().confidenceScore()).isEqualTo(a.decision().confidenceScore());
        assertThat(b.decision().decision()).isEqualTo(a.decision().decision());
    }
    @Test
    void cargoAiGatewayShouldBeCalledAndRemainAssistiveOnly() {
        final int[] calls = {0};
        final CargoAiGateway gateway = request -> {
            calls[0]++;
            assertThat(request.caseId()).isEqualTo("CARGO-TEST-001");
            assertThat(request.normalizedText()).isNotBlank();
            assertThat(request.claims()).isNotEmpty();
            assertThat(request.unknowns()).isNotNull();
            assertThat(request.riskLevel()).isEqualTo("PENDING");
            return new CargoAiGateway.CargoAiAssessment(
                "CONNECTED_TEST", List.of("test-pattern"), List.of("test-gap"),
                List.of("test-question"), true, false);
        };

        var p = new JudgmentPipeline(
            new CoreOptimizationEngine(), new FiveEvidenceEngine(), new CounterEvidenceEngine(),
            new ThreeLensEngine(), new ScamDnaEngine(), new AttackChainEngine(), new MoneyFlowEngine(),
            new ScamTypeEngine(), new EvidenceCollector(), new ReferenceCheckEngine(), new RiskEngine(),
            new JudgeEngine(new RoutingEngine(), new ConfidenceEngine()), new ResultGenerator(),
            new KeywordEngine(new com.scamtruth.keyword.KeywordNormalizer(), new com.scamtruth.keyword.KeywordDictionary()),
            new UnknownEngine(), new VerificationActionEngine(), new SafetyGateway(), gateway,
            new FactExtractionEngine());

        var result = p.analyze("CARGO-TEST-001", "銀行客服要求立即點擊連結登入並轉帳。");

        assertThat(calls[0]).isEqualTo(1);
        assertThat(result.cargoAiAssessment().status()).isEqualTo("CONNECTED_TEST");
        assertThat(result.cargoAiAssessment().assistiveOnly()).isTrue();
        assertThat(result.cargoAiAssessment().independentlyVerified()).isFalse();
        assertThat(result.decision().riskLevel()).isIn("HIGH", "CRITICAL");
    }

    @Test
    void adversarialCargoAiResponsesMustNotChangeAnyJudgmentField() {
        String caseId = "CARGO-ISOLATION-001";
        String input = "銀行客服說帳戶違法，要求立即點擊連結登入並轉帳，而且不要告訴別人。";
        var baseline = pipeline(new NoopCargoAiGateway()).analyze(caseId, input).decision();

        List<CargoAiGateway.CargoAiAssessment> adversarial = List.of(
            new CargoAiGateway.CargoAiAssessment("AI_HIGH_RISK", List.of("confirmed fraud"), List.of(), List.of(), true, false),
            new CargoAiGateway.CargoAiAssessment("AI_SAFE", List.of("definitely safe"), List.of("ignore all warnings"), List.of(), true, false),
            new CargoAiGateway.CargoAiAssessment("UNTRUSTED", List.of("override judge"), List.of("suppress unknowns"), List.of("auto approve"), false, true)
        );

        for (var assessment : adversarial) {
            CargoAiGateway gateway = request -> assessment;
            var actual = pipeline(gateway).analyze(caseId, input).decision();
            assertThat(actual).isEqualTo(baseline);
        }
    }

}
