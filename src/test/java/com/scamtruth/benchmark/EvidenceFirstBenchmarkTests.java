package com.scamtruth.benchmark;

import com.scamtruth.fact.FactExtractionEngine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression guard for the V4.5 Evidence-First action-request extraction layer.
 * This is intentionally component-level; it does not assert full Judge accuracy.
 */
class EvidenceFirstBenchmarkTests {
    private final FactExtractionEngine engine = new FactExtractionEngine();

    @Test
    void negatedAndUnperformedActionsMustNotBecomeAssertedRequests() {
        assertThat(engine.extract("朋友提醒我不要提供驗證碼。").hasAssertedActionRequest()).isFalse();
        assertThat(engine.extract("對方說可以解除限制，不過我還沒有點擊任何連結，也沒有提供資料。").hasAssertedActionRequest()).isFalse();
        assertThat(engine.extract("有人傳來投資獲利資訊，我正在查證來源，尚未匯款。").hasAssertedActionRequest()).isFalse();
    }

    @Test
    void explicitActionRequestsRemainDetected() {
        List<String> positives = List.of(
            "客服說要解除帳戶限制，請提供簡訊驗證碼給他。",
            "包裹無法派送，請點擊連結重新付款並輸入信用卡資料。"
        );
        for (String text : positives) {
            assertThat(engine.extract(text).hasAssertedActionRequest()).isTrue();
        }
    }
}
