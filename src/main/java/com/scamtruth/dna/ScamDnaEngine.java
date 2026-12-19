package com.scamtruth.dna;

import org.springframework.stereotype.Service;

@Service
public class ScamDnaEngine {
    /**
     * Judgment signals are intentionally independent from SEO KeywordEngine.
     * This engine detects scam structure from the input itself; SEO metadata
     * must never become judgment evidence.
     */
    public ScamDnaResult analyze(String text) {
        return new ScamDnaResult(
            hasAny(text, "銀行", "警察", "政府", "法院", "客服", "官方"),
            hasAny(text, "立即", "馬上", "立刻", "最後期限", "限時", "逾期"),
            hasAny(text, "中獎", "獲利", "高額回報", "免費", "優惠", "獎金"),
            hasAny(text, "違法", "停用", "凍結", "損失", "被起訴", "帳戶異常"),
            hasAny(text, "點擊", "登入", "匯款", "轉帳", "驗證碼", "密碼", "安裝"),
            hasAny(text, "不要告訴別人", "不要詢問", "不要聯絡官方", "保密")
        );
    }

    private boolean hasAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    public record ScamDnaResult(
        boolean authority, boolean urgency, boolean reward,
        boolean fear, boolean action, boolean isolation
    ) {}
}
