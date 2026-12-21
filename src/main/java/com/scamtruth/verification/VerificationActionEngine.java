package com.scamtruth.verification;

import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VerificationActionEngine {
    public VerificationPlan plan(String text, String risk) {
        return plan(text, risk, null);
    }

    public VerificationPlan plan(String text, String risk, CoreOptimizationResult core) {
        boolean elevated = "HIGH".equals(risk) || "CRITICAL".equals(risk);
        var actions = new ArrayList<String>();

        if (core != null && core.unexpectedOtpPackage()) {
            actions.add("若你沒有主動訂購或操作，先不要回覆、轉傳或提供這則簡訊中的 OTP／驗證碼。");
            actions.add("不要點擊簡訊中的包裹連結；改用你自己開啟的官方物流／商家 App 或網站查詢訂單。");
            actions.add("若簡訊要求把 OTP 告訴客服、賣家或其他人，視為重大警訊並停止後續操作。");
        } else {
            actions.add("不要使用訊息內的連結、電話或附件作為唯一查證來源。");
            actions.add("自行開啟官方 App 或手動輸入官方網站，查找相同通知或公告。");
            actions.add("使用官方網站公布的客服管道重新確認。");
        }

        actions.add("若已涉及金錢、帳戶、驗證碼或個資，先停止後續操作並保留原始訊息。");
        return new VerificationPlan(List.copyOf(actions), "https://165.npa.gov.tw/",
            elevated ? "建議使用官方 165 全民防騙網／165 專線進一步諮詢、檢舉或報案。"
                     : "若仍無法確認，可使用官方 165 管道諮詢。",
            elevated ? "HUMAN_ASSIST_RECOMMENDED" : "SELF_VERIFY_FIRST");
    }

    public record VerificationPlan(List<String> actions, String official165Url, String guidance165, String gatewayStatus) {}
}
