package com.scamtruth.unknown;

import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UnknownEngine {
    public UnknownResult analyze(String text) { return analyze(text, null); }

    public UnknownResult analyze(String text, CoreOptimizationResult core) {
        List<String> unknowns = new ArrayList<>();
        // A phrase in user text is not source authentication. Keep this unknown
        // until a trusted verifier binds a result to the exact source and time.
        unknowns.add("真實官方來源尚未確認");
        if (!hasAny(text, "公告", "通知編號", "案件編號", "訂單編號")) unknowns.add("原始通知、公告或訂單依據尚未確認");
        if (hasAny(text, "http://", "https://", "網址", "連結")) unknowns.add("連結真實目的地尚未確認");
        if (hasAny(text, "銀行", "客服", "警察", "政府", "法院", "官方") && !hasAny(text, "電話", "客服專線")) unknowns.add("聲稱機構的官方聯絡管道尚未確認");

        if (core != null && core.unexpectedOtpPackage()) {
            unknowns.add("是否為使用者本人主動訂購／操作尚未確認");
            unknowns.add("OTP 的實際用途與觸發來源尚未確認");
            unknowns.add("簡訊寄件來源與物流／商家之間的真實關聯尚未確認");
        }

        int coverage = Math.max(0, Math.min(100, 100 - unknowns.size() * 15));
        return new UnknownResult(List.copyOf(unknowns), coverage);
    }

    private boolean hasAny(String t, String... words) {
        for (String x : words) if (t.contains(x)) return true;
        return false;
    }

    public record UnknownResult(List<String> unknowns, int evidenceCoverageScore) {}
}
