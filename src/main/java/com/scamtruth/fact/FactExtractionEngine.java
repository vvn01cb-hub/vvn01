package com.scamtruth.fact;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Evidence-first fact extraction. This layer describes what the text says;
 * it does not decide whether the message is a scam.
 */
@Service
public class FactExtractionEngine {
    private static final Pattern SENTENCE_SPLIT = Pattern.compile("(?<=[。！？!?；;\\n])\\s*");
    private static final List<String> NEGATIONS = List.of("不", "沒有", "沒", "不是", "並非", "尚未", "未", "不要", "不會", "不相信");
    private static final List<String> ACTIONS = List.of("點擊", "登入", "匯款", "轉帳", "付款", "提供", "回覆", "輸入", "填寫", "安裝", "加好友");

    public FactExtractionResult extract(String text) {
        if (text == null || text.isBlank()) return new FactExtractionResult(List.of());
        List<ExtractedFact> facts = new ArrayList<>();
        for (String raw : SENTENCE_SPLIT.split(text.trim())) {
            String sentence = raw.trim();
            if (sentence.isEmpty()) continue;
            String speaker = inferSpeaker(sentence);
            boolean negated = containsNegationNearAction(sentence);
            String action = findFirst(sentence, ACTIONS);
            String context = inferContext(sentence);
            if (action != null) {
                facts.add(new ExtractedFact(sentence, speaker, "USER", action, context, negated,
                    negated ? "文字出現否定／未完成語境；不可直接視為已執行該行動。" : "文字直接描述或要求一項操作。"));
            } else {
                facts.add(new ExtractedFact(sentence, speaker, "UNKNOWN", "", context, false,
                    "已抽取為文字事實，但尚未辨識明確操作要求。"));
            }
        }
        return new FactExtractionResult(List.copyOf(facts));
    }

    private boolean containsNegationNearAction(String sentence) {
        String lower = sentence.toLowerCase(Locale.ROOT);
        for (String action : ACTIONS) {
            int idx = lower.indexOf(action.toLowerCase(Locale.ROOT));
            if (idx >= 0) {
                int start = Math.max(0, idx - 8);
                String window = sentence.substring(start, idx);
                for (String negation : NEGATIONS) if (window.contains(negation)) return true;
            }
        }
        return false;
    }

    private String inferSpeaker(String sentence) {
        if (sentence.contains("我") || sentence.contains("本人")) return "USER_OR_FIRST_PERSON";
        if (sentence.contains("對方") || sentence.contains("客服") || sentence.contains("銀行") || sentence.contains("警方") || sentence.contains("物流")) return "CLAIMED_EXTERNAL_PARTY";
        return "UNKNOWN_SPEAKER";
    }

    private String inferContext(String sentence) {
        if (containsAny(sentence, "包裹", "物流", "宅配", "取貨")) return "DELIVERY";
        if (containsAny(sentence, "銀行", "帳戶", "匯款", "轉帳", "付款")) return "FINANCIAL";
        if (containsAny(sentence, "驗證碼", "OTP", "密碼", "登入")) return "ACCOUNT_SECURITY";
        if (containsAny(sentence, "中獎", "獲利", "投資")) return "REWARD_OR_INVESTMENT";
        return "GENERAL";
    }

    private String findFirst(String text, List<String> candidates) {
        for (String candidate : candidates) if (text.contains(candidate)) return candidate;
        return null;
    }

    private boolean containsAny(String text, String... candidates) {
        for (String candidate : candidates) if (text.toLowerCase(Locale.ROOT).contains(candidate.toLowerCase(Locale.ROOT))) return true;
        return false;
    }

    public record FactExtractionResult(List<ExtractedFact> facts) {
        public FactExtractionResult { facts = facts == null ? List.of() : List.copyOf(facts); }
        public boolean hasAssertedActionRequest() { return facts.stream().anyMatch(f -> !f.negated() && !f.action().isBlank()); }
    }

    public record ExtractedFact(String sentence, String speaker, String target, String action,
                                String context, boolean negated, String explanation) {}
}
