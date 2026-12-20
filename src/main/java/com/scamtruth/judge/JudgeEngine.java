package com.scamtruth.judge;

import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult;
import com.scamtruth.evidence.EvidenceMatrix;
import com.scamtruth.routing.RoutingEngine;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class JudgeEngine {
    private final RoutingEngine routingEngine;
    private final ConfidenceEngine confidenceEngine;
    public JudgeEngine(RoutingEngine routingEngine, ConfidenceEngine confidenceEngine) { this.routingEngine = routingEngine; this.confidenceEngine = confidenceEngine; }

    public JudgeDecision judge(EvidenceMatrix matrix) { return judge(matrix, null, null); }

    public JudgeDecision judge(EvidenceMatrix matrix, UnknownResult unknowns, CounterEvidenceResult counter) { return judge(matrix, unknowns, counter, null); }

    public JudgeDecision judge(EvidenceMatrix matrix, UnknownResult unknowns, CounterEvidenceResult counter, CoreOptimizationResult core) {
        var confidence = confidenceEngine.calculate(matrix.risk(), matrix.fiveEvidence(), unknowns, counter);
        int coverage = unknowns == null ? 0 : unknowns.evidenceCoverageScore();
        boolean independentCounterEvidenceSufficient = counter != null && !counter.insufficientIndependentCounterEvidence();
        String routing = routingEngine.route(matrix.risk().level(), confidence.score(), coverage,
                independentCounterEvidenceSufficient);
        List<ReasonCode> reasons = new ArrayList<>(); var dna = matrix.scamDna();
        if (dna.authority()) reasons.add(ReasonCode.AUTHORITY); if (dna.urgency()) reasons.add(ReasonCode.URGENCY);
        if (dna.action()) reasons.add(ReasonCode.ACTION_REQUEST); if (dna.isolation()) reasons.add(ReasonCode.ISOLATION);
        if (dna.fear()) reasons.add(ReasonCode.FEAR); if (dna.reward()) reasons.add(ReasonCode.REWARD);
        if (core != null && core.otpRequested()) reasons.add(ReasonCode.OTP_CREDENTIAL_REQUEST);
        if (core != null && core.unexpectedOtpPackage()) reasons.add(ReasonCode.UNEXPECTED_PACKAGE);
        if (core != null && core.linkDetected()) reasons.add(ReasonCode.LINK_VERIFICATION_REQUIRED);
        if (core != null && core.financialDetected()) reasons.add(ReasonCode.FINANCIAL_ACTION);
        String decision = switch (routing) { case "HUMAN_FIRST" -> "REVIEW_REQUIRED"; case "HUMAN_REVIEW" -> "VERIFY"; default -> "AUTO_REVIEW"; };
        String conclusion = core != null && core.unexpectedOtpPackage()
            ? "偵測到不明包裹＋OTP／驗證碼情境；目前不能僅憑文字證明是詐騙，但在來源與是否為本人操作未確認前，不應提供或轉傳驗證碼。"
            : switch (matrix.risk().level()) {
            case "CRITICAL" -> "目前出現多項高風險特徵，應優先停止高風險操作並查證。";
            case "HIGH" -> "目前證據顯示高度可疑，建議人工複核。";
            case "MEDIUM" -> "存在可疑特徵，需要進一步查證。";
            default -> "目前證據不足以支持高風險判斷；仍應保留未知項目並自行查證。";
        };
        return new JudgeDecision(matrix.risk().score(), matrix.risk().level(), confidence.score(), confidence.level(), routing,
            decision, List.copyOf(reasons), conclusion, "先停止高風險操作，透過獨立官方管道查證。必要時由使用者自行前往 165 官方管道諮詢、檢舉或報案。");
    }
}
