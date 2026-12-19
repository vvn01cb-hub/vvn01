package com.scamtruth.scamtype;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScamTypeEngine {
    public ScamTypeResult classify(String text) {
        var types = new java.util.ArrayList<String>();
        add(types, text, "IMPERSONATION", "銀行", "警察", "政府", "法院", "客服", "官方");
        add(types, text, "PHISHING", "點擊連結", "登入", "網址", "驗證碼", "網站");
        add(types, text, "MONEY_FLOW", "匯款", "轉帳", "入金", "保證金", "手續費", "提款");
        add(types, text, "ACCOUNT_VERIFICATION", "驗證碼", "密碼", "帳戶", "身分證");
        add(types, text, "JOB_SCAM", "求職", "兼職", "刷單", "打工", "薪資");
        add(types, text, "SHOPPING_SCAM", "購物", "賣場", "物流", "包裹", "貨到付款");
        add(types, text, "PRIZE_SUBSIDY", "中獎", "補助", "獎金", "普發", "福利");
        add(types, text, "SOCIAL_ENGINEERING", "不要告訴別人", "保密", "只能按照指示", "不要詢問");
        add(types, text, "SECONDARY_SCAM", "追回", "退款", "解凍", "追損", "二次");
        if (types.size() >= 2) types.add("COMPLEX_SCAM");
        return new ScamTypeResult(List.copyOf(types), types.size() >= 2);
    }
    private void add(List<String> out, String text, String type, String... words) { for (var w: words) if (text.contains(w)) { out.add(type); return; } }
    public record ScamTypeResult(List<String> types, boolean multiScam) {}
}
