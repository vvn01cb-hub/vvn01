package com.scamtruth.collector;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class EvidenceCollector {
    private static final Pattern URL = Pattern.compile("https?://[^\\s\\u3000]+|www\\.[^\\s\\u3000]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)(?:\\+886[- ]?9\\d{2}[- ]?\\d{3}[- ]?\\d{3}|09\\d{2}[- ]?\\d{3}[- ]?\\d{3})(?!\\d)");
    private static final Pattern ACCOUNT = Pattern.compile("(?:LINE(?: ID)?|帳號|賣場帳號|客服帳號)\\s*[:：]?\\s*([A-Za-z0-9._@-]{3,40})", Pattern.CASE_INSENSITIVE);

    public CollectedSignals collect(String text) {
        return new CollectedSignals(find(URL, text), find(PHONE, text), findGroup(ACCOUNT, text),
            hasAny(text, "匯款", "轉帳", "入金", "保證金", "手續費", "提款", "解凍"),
            hasAny(text, "驗證碼", "密碼", "身分證", "信用卡", "銀行帳號", "個資"));
    }

    private List<String> find(Pattern pattern, String text) {
        var m = pattern.matcher(text); var out = new java.util.ArrayList<String>();
        while (m.find()) out.add(m.group());
        return List.copyOf(out);
    }
    private List<String> findGroup(Pattern pattern, String text) {
        var m = pattern.matcher(text); var out = new java.util.ArrayList<String>();
        while (m.find()) out.add(m.group(1));
        return List.copyOf(out);
    }
    private boolean hasAny(String text, String... words) { for (var w: words) if (text.contains(w)) return true; return false; }

    public record CollectedSignals(List<String> urls, List<String> phoneNumbers, List<String> accounts,
                                   boolean moneyRequest, boolean sensitiveDataRequest) {}
}
