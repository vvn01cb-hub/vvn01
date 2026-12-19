package com.scamtruth;

import com.scamtruth.keyword.KeywordCategory;
import com.scamtruth.keyword.KeywordEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class KeywordEngineTests {
    @Autowired KeywordEngine keywordEngine;

    @Test
    void detectsNormalizedFullWidthAndSpacing() {
        var matches = keywordEngine.match("  銀行：您的帳戶即將停用！請　立即登入並提供驗證碼  ");
        assertThat(matches).anyMatch(m -> m.category() == KeywordCategory.AUTHORITY);
        assertThat(matches).anyMatch(m -> m.category() == KeywordCategory.URGENCY);
        assertThat(matches).anyMatch(m -> m.category() == KeywordCategory.ACTION);
        assertThat(matches).anyMatch(m -> m.category() == KeywordCategory.FEAR);
    }

    @Test
    void officialVerificationKeywordIsTraceable() {
        var matches = keywordEngine.match("請透過官方網站查詢公開資訊");
        assertThat(matches).anyMatch(m -> m.category() == KeywordCategory.VERIFICATION);
    }
}
