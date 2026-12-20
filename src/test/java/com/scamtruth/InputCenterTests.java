package com.scamtruth;

import com.scamtruth.input.InputCenter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InputCenterTests {
    @Autowired InputCenter inputCenter;

    @Test
    void highRiskMessageRoutesToHumanFirst() {
        var result = inputCenter.analyze(
            "銀行通知：您的帳戶即將停用，請立即點擊登入並提供驗證碼，不要告訴別人"
        );
        assertThat(result.decision().riskScore()).isGreaterThanOrEqualTo(70);
        assertThat(result.decision().routing()).isEqualTo("HUMAN_FIRST");
        assertThat(result.decision().reasonCodes()).contains(com.scamtruth.judge.ReasonCode.URGENCY, com.scamtruth.judge.ReasonCode.ACTION_REQUEST);
    }

    @Test
    void sameCaseIdIsIdempotent() {
        String caseId = "CASE-001";
        var first = inputCenter.analyze(caseId, "請透過官方網站查看公開資訊");
        var second = inputCenter.analyze(caseId, "立即匯款到指定帳戶");
        assertThat(second).isEqualTo(first);
        assertThat(second.caseId()).isEqualTo(caseId);
        assertThat(second.originalText()).isEqualTo("請透過官方網站查看公開資訊");
    }


    @Test
    void sensitiveInputIsMaskedBeforeAnalysisAndPersistence() {
        String caseId = "CASE-DLP-001";
        var result = inputCenter.analyze(caseId, "請核對身分證 A123456789，OTP: 839201");
        assertThat(result.originalText()).doesNotContain("A123456789", "839201");
        var loaded = inputCenter.analyze(caseId, "different text must not replace the first result");
        assertThat(loaded.originalText()).doesNotContain("A123456789", "839201");
    }

    @Test
    void blankCaseIdIsRejected() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> inputCenter.analyze("", "測試"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void blankTextIsRejected() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> inputCenter.analyze("CASE-EMPTY", " "))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void normalMessageDoesNotAutomaticallyBecomeHighRisk() {
        var result = inputCenter.analyze("請查看官方網站的公開資訊");
        assertThat(result.decision().riskLevel()).isNotEqualTo("CRITICAL");
    }
}
