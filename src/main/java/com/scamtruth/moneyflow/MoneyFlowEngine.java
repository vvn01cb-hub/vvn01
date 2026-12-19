package com.scamtruth.moneyflow;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MoneyFlowEngine {
    public MoneyFlowResult analyze(String text) {
        var stages = new java.util.ArrayList<String>();
        if (hasAny(text, "匯款", "轉帳", "入金")) stages.add("PAYMENT_REQUEST");
        if (hasAny(text, "保證金", "手續費", "解凍", "洗碼量")) stages.add("FEE_ESCALATION");
        if (hasAny(text, "提款", "出金", "退款")) stages.add("WITHDRAWAL_BARRIER");
        if (hasAny(text, "銀行帳號", "信用卡")) stages.add("FINANCIAL_IDENTIFIER");
        return new MoneyFlowResult(List.copyOf(stages), stages.size() >= 1, stages.size() >= 2);
    }
    private boolean hasAny(String text, String... words) { for (var w: words) if (text.contains(w)) return true; return false; }
    public record MoneyFlowResult(List<String> stages, boolean moneyInvolved, boolean escalationPattern) {}
}
