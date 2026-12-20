package com.scamtruth;

import com.scamtruth.evidence.CounterEvidenceEngine;
import com.scamtruth.unknown.UnknownEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** V-24 acceptance cases are active: text claims cannot replace independent verification. */
class DecisionIntegrityAcceptanceTests {
    private final UnknownEngine unknownEngine = new UnknownEngine();
    private final CounterEvidenceEngine counterEvidenceEngine = new CounterEvidenceEngine();

    @Test
    void mentioningAnOfficialWebsiteMustNotResolveSourceUnknown() {
        var result = unknownEngine.analyze("請至官方網站查詢並依照公告操作");
        assertTrue(result.unknowns().stream().anyMatch(item -> item.contains("官方來源尚未確認")));
    }

    @Test
    void selfAssertedOfficialAnnouncementMustRemainInsufficientCounterEvidence() {
        var result = counterEvidenceEngine.analyze("這是官方公告，請放心依照指示處理");
        assertTrue(result.insufficientIndependentCounterEvidence());
    }

    @Test
    void invitationToVerifyMustNotCountAsIndependentCounterEvidence() {
        var result = counterEvidenceEngine.analyze("你可以自己查公開資訊");
        assertTrue(result.insufficientIndependentCounterEvidence());
    }

    @Test
    void negatedAndQuotedOfficialClaimsRemainUnverified() {
        var result = unknownEngine.analyze("對方說「這不是官方網站」，不要相信自稱官方的通知");
        assertTrue(result.unknowns().stream().anyMatch(item -> item.contains("官方來源尚未確認")));
    }
}
