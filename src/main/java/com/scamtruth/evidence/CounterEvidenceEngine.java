package com.scamtruth.evidence;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CounterEvidenceEngine {
    public CounterEvidenceResult analyze(String text) {
        List<String> checks = new ArrayList<>();
        if (hasAny(text, "官方公告", "官方網站", "官方App", "官方 APP"))
            checks.add("訊息提到官方管道，但『自稱官方』不是獨立驗證。");
        if (hasAny(text, "自己查", "自行查證", "可查證", "公開資訊"))
            checks.add("訊息允許查證；仍應使用自行開啟的官方管道確認。");
        if (hasAny(text, "不要告訴別人", "不要詢問", "不要聯絡官方", "保密"))
            checks.add("要求隔離或保密，反而是重要風險訊號。");
        if (checks.isEmpty()) checks.add("目前沒有可由輸入文字獨立確認的反證；缺少反證不等於詐騙成立。");

        // No trusted external verifier is wired into this engine. Therefore
        // none of these text-derived findings can qualify as independent counter-evidence.
        return new CounterEvidenceResult(List.copyOf(checks), true);
    }

    private boolean hasAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    public record CounterEvidenceResult(List<String> findings, boolean insufficientIndependentCounterEvidence) {}
}
