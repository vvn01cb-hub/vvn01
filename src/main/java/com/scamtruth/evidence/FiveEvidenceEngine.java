package com.scamtruth.evidence;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.fact.FactExtractionEngine.FactExtractionResult;

@Service
public class FiveEvidenceEngine {
    public FiveEvidence analyze(String text) { return analyze(text, null, null); }

    public FiveEvidence analyze(String text, CoreOptimizationResult core) { return analyze(text, core, null); }

    public FiveEvidence analyze(String text, CoreOptimizationResult core, FactExtractionResult facts) {
        boolean actionRequested = facts != null ? facts.hasAssertedActionRequest() : hasAny(text, "點擊", "登入", "匯款", "轉帳", "驗證碼", "密碼", "安裝", "提供", "回覆", "填寫");
        List<EvidenceItem> fact = new ArrayList<>();
        fact.add(actionRequested
                ? item("FACT", "訊息要求或引導使用者採取特定行動", 25, 95,
                        "INPUT_TEXT", EvidenceItem.Direction.SUPPORT,
                        "可直接從輸入文字觀察。")
                : item("FACT", "目前未觀察到明確的高風險操作要求", 5, 80,
                        "INPUT_TEXT", EvidenceItem.Direction.CONTRADICT,
                        "沒有操作要求不代表訊息一定安全。"));
        if (core != null && core.unexpectedOtpPackage()) {
            fact.add(item("FACT", "偵測到『不明包裹＋OTP／驗證碼』情境，且是否由使用者主動操作尚未確認", 55, 92,
                    "CORE_OPTIMIZATION", EvidenceItem.Direction.SUPPORT,
                    "這是情境風險訊號，不等於已證明為詐騙；應先走獨立官方查證。"));
        }
        if (core != null && core.otpRequested()) {
            fact.add(item("FACT", "訊息可能要求提供或輸入一次性驗證碼", 70, 95,
                    "CORE_OPTIMIZATION", EvidenceItem.Direction.SUPPORT,
                    "OTP 屬於敏感驗證資訊；不應因簡訊自稱物流、客服或其他身分而直接提供。"));
        }

        List<EvidenceItem> source = new ArrayList<>();
        if (hasAny(text, "官方網站", "官方App", "官方 APP")) {
            source.add(item("SOURCE", "訊息聲稱可透過官方管道處理", 5, 60,
                    "INPUT_TEXT", EvidenceItem.Direction.SUPPORT,
                    "訊息中的『官方』聲稱本身不是獨立來源，仍需自行開啟官方管道查證。"));
        } else {
            source.add(item("SOURCE", "訊息來源尚未完成獨立驗證", 35, 75,
                    "INPUT_TEXT", EvidenceItem.Direction.SUPPORT,
                    "來源未經獨立管道確認。"));
        }

        List<EvidenceItem> logic = new ArrayList<>();
        if (hasAny(text, "立即", "馬上", "最後期限", "不然")) {
            logic.add(item("LOGIC", "存在時間壓力或後果式推論", 35, 80,
                    "INPUT_TEXT", EvidenceItem.Direction.SUPPORT,
                    "時間壓力可能壓縮查證空間。"));
        } else {
            logic.add(item("LOGIC", "未偵測到明顯時間壓力", 10, 60,
                    "INPUT_TEXT", EvidenceItem.Direction.CONTRADICT,
                    "這只能降低部分警戒，不能單獨證明安全。"));
        }

        List<EvidenceItem> psychology = new ArrayList<>();
        if (hasAny(text, "違法", "停用", "損失", "中獎", "獲利", "立即")) {
            psychology.add(item("PSYCHOLOGY", "存在可能的恐懼、獎賞或急迫誘因", 40, 80,
                    "INPUT_TEXT", EvidenceItem.Direction.SUPPORT,
                    "只分析訊息中的操控模式，不對任何人做人格診斷。"));
        } else {
            psychology.add(item("PSYCHOLOGY", "未偵測到明顯心理壓力詞", 5, 60,
                    "INPUT_TEXT", EvidenceItem.Direction.CONTRADICT,
                    "沒有明顯詞彙不代表不存在操控。"));
        }

        List<EvidenceItem> counter = new ArrayList<>();
        if (hasAny(text, "公開資訊", "可查證", "自己查", "自行查證")) {
            counter.add(item("COUNTER", "訊息提供或允許進一步查證的方向", 8, 60,
                    "INPUT_TEXT", EvidenceItem.Direction.CONTRADICT,
                    "這只是查證方向，不代表訊息本身已被證實。"));
        } else {
            counter.add(item("COUNTER", "目前沒有足夠獨立反證", 0, 50,
                    "ANALYSIS", EvidenceItem.Direction.CONTRADICT,
                    "缺少反證不等於詐騙成立。"));
        }

        return new FiveEvidence(fact, List.copyOf(source), List.copyOf(logic),
                List.copyOf(psychology), List.copyOf(counter));
    }

    private EvidenceItem item(String type, String content, int strength, int confidence,
                              String source, EvidenceItem.Direction direction, String explanation) {
        return new EvidenceItem(type, content, source, strength, direction, confidence, explanation);
    }

    private boolean hasAny(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }
}
