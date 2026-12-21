package com.scamtruth.reference;

import com.scamtruth.collector.EvidenceCollector.CollectedSignals;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReferenceCheckEngine {
    public ReferenceResult check(CollectedSignals signals) {
        var findings = new java.util.ArrayList<String>();
        if (!signals.urls().isEmpty()) findings.add("發現網址，應獨立開啟官方網站查證，不要以訊息內連結作為唯一依據。");
        if (!signals.phoneNumbers().isEmpty()) findings.add("發現電話號碼，應使用官方公開客服電話反查，不要直接回撥訊息提供的號碼。");
        if (!signals.accounts().isEmpty()) findings.add("發現帳號識別資訊，可作為後續官方查詢／人工查證的索引，但目前未代表已確認涉詐。");
        if (findings.isEmpty()) findings.add("目前沒有可供外部查證的網址、電話或帳號識別項目。");
        return new ReferenceResult(List.copyOf(findings), signals.urls().size() + signals.phoneNumbers().size() + signals.accounts().size());
    }
    public record ReferenceResult(List<String> findings, int identifierCount) {}
}
