package com.scamtruth.core;

import com.scamtruth.keyword.KeywordNormalizer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Highest-priority reasoning gate. It normalizes input, extracts claims and
 * identifies high-value scenarios before any risk/judge decision is made.
 * SEO metadata is deliberately outside this engine.
 */
@Service
public class CoreOptimizationEngine {
    private static final Pattern OTP_NUMBER = Pattern.compile("(?<!\\d)\\d{4,8}(?!\\d)");
    private final KeywordNormalizer normalizer = new KeywordNormalizer();

    public CoreGateResult preflight(String caseId, String text) {
        if (caseId == null || caseId.isBlank()) throw new IllegalArgumentException("caseId 不可為空");
        if (text == null || text.isBlank()) throw new IllegalArgumentException("分析內容不可為空");
        if (text.length() > 20000) throw new IllegalArgumentException("分析內容過長");
        return new CoreGateResult("CORE_READY", true, "CORE_OPTIMIZATION");
    }

    public CoreOptimizationResult optimize(String caseId, String text) {
        preflight(caseId, text);
        String normalized = normalizer.normalize(text);
        String compact = normalized.replaceAll("[\\u0000-\\u001F]", " ").replaceAll("\\s+", " ").trim();

        boolean otp = hasAny(compact, "驗證碼", "OTP", "一次性密碼", "動態密碼", "認證碼");
        boolean packageMessage = hasAny(compact, "包裹", "包裹到", "物流", "宅配", "貨運", "取貨", "配送");
        boolean unexpected = otp && packageMessage && !hasAny(compact, "我申請", "我訂購", "我本人", "我的訂單", "本人操作");
        boolean asksForOtp = otp && hasAny(compact, "提供", "回覆", "告知", "輸入", "轉給", "告訴", "拍照");
        boolean link = hasAny(compact, "http://", "https://", "網址", "連結", "點擊");
        boolean financial = hasAny(compact, "匯款", "轉帳", "信用卡", "銀行帳號", "付款");

        var claims = new ArrayList<String>();
        if (packageMessage) claims.add("訊息涉及包裹／物流情境");
        if (otp) claims.add("訊息涉及一次性驗證碼／OTP");
        if (unexpected) claims.add("包裹＋OTP 情境與使用者是否主動操作尚未確認");
        if (asksForOtp) claims.add("訊息可能要求提供或輸入驗證碼");
        if (link) claims.add("訊息包含或暗示連結查證行動");
        if (financial) claims.add("訊息涉及金錢或付款操作");
        if (claims.isEmpty()) claims.add("目前未抽取到明確高價值主張；仍保留未知狀態");

        int boost = 0;
        if (otp) boost += 8;
        if (unexpected) boost += 12;
        if (asksForOtp) boost += 15;
        if (link && otp) boost += 5;
        if (financial && otp) boost += 8;
        boost = Math.min(35, boost);

        return new CoreOptimizationResult(
            "CORE_READY", true, "CORE_OPTIMIZATION", compact, List.copyOf(claims),
            otp, packageMessage, unexpected, asksForOtp, link, financial, boost,
            List.of(
                "先保留原始訊息，不回覆、不轉傳驗證碼。",
                "不要使用簡訊中的連結或電話作為唯一查證來源。",
                "若不記得自己有包裹或操作，先透過官方 App／官方網站查詢。"
            ),
            OTP_NUMBER.matcher(compact).find()
        );
    }

    private boolean hasAny(String text, String... words) {
        for (String word : words) if (text.toUpperCase().contains(word.toUpperCase())) return true;
        return false;
    }

    public record CoreGateResult(String status, boolean ready, String stage) {}

    public record CoreOptimizationResult(
        String status,
        boolean ready,
        String stage,
        String normalizedText,
        List<String> extractedClaims,
        boolean otpDetected,
        boolean packageDetected,
        boolean unexpectedOtpPackage,
        boolean otpRequested,
        boolean linkDetected,
        boolean financialDetected,
        int riskBoost,
        List<String> immediateSafetyActions,
        boolean possibleNumericOtp
    ) {}
}
