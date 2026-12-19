package com.scamtruth;

import com.scamtruth.fact.FactExtractionEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactExtractionEngineTests {
    @Test
    void distinguishesNegatedActionFromAssertedRequest() {
        var engine = new FactExtractionEngine();
        var result = engine.extract("對方說要付款，但我沒有付款，也沒有點擊連結。");
        assertFalse(result.hasAssertedActionRequest());
        assertTrue(result.facts().stream().anyMatch(FactExtractionEngine.ExtractedFact::negated));
    }

    @Test
    void extractsSpeakerContextAndAction() {
        var engine = new FactExtractionEngine();
        var result = engine.extract("對方客服要求我提供驗證碼，今天不處理就停用帳戶。");
        assertTrue(result.facts().stream().anyMatch(f -> f.speaker().equals("CLAIMED_EXTERNAL_PARTY")));
        assertTrue(result.facts().stream().anyMatch(f -> f.action().equals("提供")));
        assertTrue(result.facts().stream().anyMatch(f -> f.context().equals("ACCOUNT_SECURITY")));
    }
}
