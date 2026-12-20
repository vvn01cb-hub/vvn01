package com.scamtruth;

import com.scamtruth.attackchain.AttackChainEngine;
import com.scamtruth.collector.EvidenceCollector;
import com.scamtruth.core.CoreOptimizationEngine;
import com.scamtruth.dna.ScamDnaEngine;
import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.evidence.FiveEvidenceEngine;
import com.scamtruth.lens.ThreeLensEngine;
import com.scamtruth.moneyflow.MoneyFlowEngine;
import com.scamtruth.reference.ReferenceCheckEngine;
import com.scamtruth.scamtype.ScamTypeEngine;
import com.scamtruth.unknown.UnknownEngine;
import com.scamtruth.verification.VerificationActionEngine;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
        var result = new ThreeLensEngine().analyze("請立即處理，否則帳戶將停用，不要告訴別人");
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
        assertThat(result.insufficientIndependentCounterEvidence()).isTrue();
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
        assertThat(result.types()).contains("IMPERSONATION", "PHISHING", "MONEY_FLOW", "ACCOUNT_VERIFICATION");
        assertThat(result.types()).contains("COMPLEX_SCAM");
        assertThat(result.multiScam()).isTrue();
    }

    @Test
    void referenceCheckEngineReturnsIdentifiersWithoutClaimingTheyAreVerified() {
        var signals = new EvidenceCollector.CollectedSignals(
            java.util.List.of("https://example.invalid"),
            java.util.List.of("0912345678"),
            java.util.List.of("support_123"),
            false,
            false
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
        var engine = new CoreOptimizationEngine();
        var result = engine.optimize("case-smoke-001", "物流通知包裹異常，請輸入OTP驗證碼");
        assertThat(result.ready()).isTrue();
        assertThat(result.otpDetected()).isTrue();
        assertThat(result.packageDetected()).isTrue();
        assertThat(result.unexpectedOtpPackage()).isTrue();
        assertThat(result.riskBoost()).isPositive();
        assertThat(result.immediateSafetyActions()).isNotEmpty();
    }
}
