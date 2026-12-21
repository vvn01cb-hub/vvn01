package com.scamtruth.lens;

import org.springframework.stereotype.Service;

@Service
public class ThreeLensEngine {
    public ThreeLensResult analyze(String text) {
        return new ThreeLensResult(
            hasAny(text, "一定", "所以", "不然"),
            hasAny(text, "立即", "害怕", "違法", "停用", "損失"),
            hasAny(text, "不要告訴別人", "不要詢問", "只能按照指示")
        );
    }

    private boolean hasAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    public record ThreeLensResult(boolean logic, boolean psychology, boolean manipulation) {}
}
