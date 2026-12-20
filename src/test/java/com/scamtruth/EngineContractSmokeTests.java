package com.scamtruth;

import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.cargo.NoopCargoAiGateway;
import com.scamtruth.collector.EvidenceCollector;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.evidence.EvidenceMatrix;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.integration.CanonicalInput;
import com.scamtruth.integration.IntegrationIntegrityEngine;
import com.scamtruth.judge.JudgeEngine;
import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.risk.RiskEngine;
import com.scamtruth.routing.RoutingEngine;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.terminal.TerminalChannel;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.verification.VerificationActionEngine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EngineContractSmokeTests {

    @Test
    void fiveEvidenceEngineProducesAllFiveEvidenceGroups() {
        var result = new FiveEvidenceEngine().analyze("客服要求立即點擊連結並提供驗證碼");
        assertThat(result.fact()).isNotEmpty();
        assertThat(result.source()).isNotEmpty();
        assertThat(result.logic()).isNotEmpty();
        assertThat(result.psychology()).isNotEmpty();
        assertThat(result.counterEvidence()).isNotEmpty();
    }

    @Test
    void threeLensEngineReturnsIndependentLensSignals() {
        var result = new ThreeLensEngine().analyze("一定要立即處理，否則帳戶將停用，不要告訴別人");
        assertThat(result.logic()).isTrue();
        assertThat(result.psychology()).isTrue();
        assertThat(result.manipulation()).isTrue();
    }

    @Test
    void scamDnaEngineExtractsSixStructuralSignals() {
        var result = new ScamDnaEngine().analyze("官方客服通知最後期限，保證獲利，否則違法，請點擊並保密");
        assertThat(result.authority()).isTrue();
        assertThat(result.urgency()).isTrue();
        assertThat(result.reward()).isTrue();
        assertThat(result.fear()).isTrue();
        assertThat(result.action()).isTrue();
        assertThat(result.isolation()).isTrue();
    }

    @Test
    void counterEvidenceDoesNotTreatOfficialSelfClaimAsIndependentVerification() {
        var result = new CounterEvidenceEngine().analyze("這是官方網站公告");
        assertThat(result.findings()).anyMatch(s -> s.contains("不是獨立驗證"));
    }

    @Test
    void unknownEngineKeepsSourceAndNoticeUnknownsVisible() {
        var result = new UnknownEngine().analyze("銀行客服要求立即轉帳");
        assertThat(result.unknowns()).contains("真實官方來源尚未確認");
        assertThat(result.unknowns()).contains("原始通知、公告或訂單依據尚未確認");
    }

    @Test
    void attackChainEngineBuildsOrderedStagesFromDnaSignals() {
        var dna = new ScamDnaEngine.ScamDnaResult(true, true, true, true, true, true);
        var result = new AttackChainEngine().analyze(dna);
        assertThat(result.stages()).containsExactly("AUTHORITY", "FEAR", "REWARD", "URGENCY", "ISOLATION", "ACTION");
        assertThat(result.chained()).isTrue();
        assertThat(result.strongChain()).isTrue();
    }

    @Test
    void moneyFlowEngineSeparatesPaymentFeeAndWithdrawalStages() {
        var result = new MoneyFlowEngine().analyze("先匯款，再支付保證金手續費，最後才能提款");
        assertThat(result.stages()).containsExactly("PAYMENT_REQUEST", "FEE_ESCALATION", "WITHDRAWAL_BARRIER");
        assertThat(result.moneyInvolved()).isTrue();
        assertThat(result.escalationPattern()).isTrue();
    }

    @Test
    void scamTypeEngineCanReturnMultipleTypes() {
        var result = new ScamTypeEngine().classify("銀行客服要求點擊連結並匯款");
        assertThat(result.types()).contains("IMPERSONATION", "PHISHING", "MONEY_FLOW");
        assertThat(result.types()).contains("COMPLEX_SCAM");
        assertThat(result.multiScam()).isTrue();
    }

    @Test
    void evidenceCollectorExtractsIdentifiersAndRequestFlags() {
        var result = new EvidenceCollector().collect(
            "網址 https://example.invalid 客服電話 0912345678 LINE ID: helper_123 要求轉帳並提供驗證碼"
        );
        assertThat(result.urls()).hasSize(1);
        assertThat(result.phoneNumbers()).contains("0912345678");
        assertThat(result.accounts()).contains("helper_123");
        assertThat(result.moneyRequest()).isTrue();
        assertThat(result.sensitiveDataRequest()).isTrue();
    }

    @Test
    void referenceCheckEngineReturnsIdentifiersWithoutClaimingTheyAreVerified() {
        var signals = new EvidenceCollector.CollectedSignals(
            List.of("https://example.invalid"), List.of("0912345678"),
            List.of("support_123"), false, false
        );
        var result = new ReferenceCheckEngine().check(signals);
        assertThat(result.identifierCount()).isEqualTo(3);
        assertThat(result.findings()).hasSize(3);
        assertThat(result.findings()).anyMatch(s -> s.contains("未代表已確認涉詐"));
    }

    @Test
    void verificationActionEnginePreparesHumanGuidanceWithoutAutomaticSubmission() {
        var result = new VerificationActionEngine().plan("請提供驗證碼", "HIGH");
        assertThat(result.actions()).isNotEmpty();
        assertThat(result.official165Url()).isEqualTo("https://165.npa.gov.tw/");
        assertThat(result.gatewayStatus()).isEqualTo("HUMAN_ASSIST_RECOMMENDED");
        assertThat(result.guidance165()).contains("官方 165");
    }

    @Test
    void coreOptimizationEngineDetectsUnexpectedPackageOtpScenario() {
        var result = new CoreOptimizationEngine().optimize(
            "case-smoke-001", "物流通知包裹異常，請輸入OTP驗證碼"
        );
        assertThat(result.ready()).isTrue();
        assertThat(result.otpDetected()).isTrue();
        assertThat(result.packageDetected()).isTrue();
        assertThat(result.unexpectedOtpPackage()).isTrue();
        assertThat(result.riskBoost()).isPositive();
        assertThat(result.immediateSafetyActions()).isNotEmpty();
    }

    @Test
    void judgeEngineProducesDecisionFromAnExplicitEvidenceMatrix() {
        var five = new FiveEvidence(List.of(), List.of(), List.of(), List.of(), List.of());
        var matrix = new EvidenceMatrix(
            five,
            new ThreeLensEngine.ThreeLensResult(false, false, false),
            new ScamDnaEngine.ScamDnaResult(false, false, false, false, false, false),
            new RiskEngine.RiskResult(0, "LOW"),
            new CounterEvidenceEngine.CounterEvidenceResult(List.of("尚無獨立反證"), true),
            new EvidenceCollector.CollectedSignals(List.of(), List.of(), List.of(), false, false),
            new ReferenceCheckEngine.ReferenceResult(List.of("無可查識別資訊"), 0),
            new ScamTypeEngine.ScamTypeResult(List.of(), false),
            new AttackChainEngine.AttackChainResult(List.of(), false, false),
            new MoneyFlowEngine.MoneyFlowResult(List.of(), false, false)
        );

        var decision = new JudgeEngine(new RoutingEngine(), new ConfidenceEngine()).judge(matrix);

        assertThat(decision.routing()).isEqualTo("HUMAN_REVIEW");
        assertThat(decision.decision()).isEqualTo("VERIFY");
        assertThat(decision.riskScore()).isZero();
        assertThat(decision.confidenceScore()).isEqualTo(50);
    }

    @Test
    void integrationIntegrityEngineAcceptsCanonicalInputAndRejectsNull() {
        var engine = new IntegrationIntegrityEngine();
        var input = CanonicalInput.terminal(TerminalChannel.WEB, "ESIVS-INTEGRITY-001", "合成測試文字");

        engine.validate(input);

        assertThatThrownBy(() -> engine.validate((CanonicalInput) null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cargoNoopGatewayIsExplicitlyDisconnectedAndAdvisoryOnly() {
        var result = new NoopCargoAiGateway().assess(
            new com.scamtruth.cargo.CargoAiGateway.CargoAiRequest(
                "ESIVS-CARGO-001", "synthetic", List.of(), List.of(), "LOW"
            )
        );

        assertThat(result.status()).isEqualTo("NOT_CONNECTED");
        assertThat(result.assistiveOnly()).isTrue();
        assertThat(result.independentlyVerified()).isFalse();
    }
}
