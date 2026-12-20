package com.scamtruth;

import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.unknown.UnknownEngine;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * V-24 acceptance cases. These remain disabled until the evidence/source
 * verification policy and trusted-source adapter contract are approved.
 * They intentionally specify the safety invariant, not an implementation.
 */
class DecisionIntegrityAcceptanceTests {

    private final UnknownEngine unknownEngine = new UnknownEngine();
    private final CounterEvidenceEngine counterEvidenceEngine = new CounterEvidenceEngine();

    @Disabled("V-24: requires approved trusted-source verification contract; text claims must not clear source uncertainty.")
    @Test
    void mentioningAnOfficialWebsiteMustNotResolveSourceUnknown() {
        var result = unknownEngine.analyze("請至官方網站查詢並依照公告操作");

        assertTrue(result.unknowns().stream()
                .anyMatch(item -> item.contains("官方來源尚未確認")));
    }

    @Disabled("V-24: requires approved counter-evidence policy; self-asserted official claims are not independent counter-evidence.")
    @Test
    void selfAssertedOfficialAnnouncementMustRemainInsufficientCounterEvidence() {
        var result = counterEvidenceEngine.analyze("這是官方公告，請放心依照指示處理");

        assertTrue(result.insufficientIndependentCounterEvidence());
    }

    @Disabled("V-24: permission to verify must not be treated as verification; a phrase such as '自己查' is only a lead.")
    @Test
    void invitationToVerifyMustNotCountAsIndependentCounterEvidence() {
        var result = counterEvidenceEngine.analyze("你可以自己查公開資訊");

        assertTrue(result.insufficientIndependentCounterEvidence());
    }
}
