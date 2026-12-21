package com.scamtruth.result;

import com.scamtruth.attackchain.AttackChainEngine.AttackChainResult;
import com.scamtruth.collector.EvidenceCollector.CollectedSignals;
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.judge.JudgeDecision;
import com.scamtruth.lens.ThreeLensEngine.ThreeLensResult;
import com.scamtruth.safety.SafetyGateway.SafetyGatewayResult;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
import com.scamtruth.verification.VerificationActionEngine.VerificationPlan;

import java.util.List;

/** User-facing, audit-friendly evidence package for one scam-analysis case. */
public record EvidencePack(
    String caseId,
    String originalMessage,
    CoreOptimizationResult coreOptimization,
    List<String> suspiciousClaims,
    List<String> suspiciousUrls,
    List<String> phoneNumbers,
    List<String> accounts,
    FiveEvidence fiveEvidence,
    ThreeLensResult threeLens,
    ScamDnaResult scamDna,
    AttackChainResult attackChain,
    CounterEvidenceResult counterEvidence,
    UnknownResult unknowns,
    int riskScore,
    int confidenceScore,
    String judgmentReason,
    VerificationPlan verificationPlan,
    SafetyGatewayResult safetyGateway,
    Report165Preparation report165
) {
    public record Report165Preparation(
        String purpose,
        List<String> evidenceItems,
        List<String> identifiers,
        String userConfirmationRequired,
        String officialChannel
    ) {}

    public static EvidencePack from(String caseId, String text, CollectedSignals collected,
                                    CoreOptimizationResult core, FiveEvidence five, ThreeLensResult lens, ScamDnaResult dna,
                                    AttackChainResult chain, CounterEvidenceResult counter,
                                    UnknownResult unknowns, JudgeDecision decision,
                                    VerificationPlan verification, SafetyGatewayResult gateway) {
        var claims = new java.util.ArrayList<String>();
        if (core != null) claims.addAll(core.extractedClaims());
        if (decision != null && decision.conclusion() != null && !decision.conclusion().isBlank()) {
            claims.add(decision.conclusion());
        }
        if (collected.moneyRequest()) claims.add("訊息涉及金錢或付款操作主張");
        if (collected.sensitiveDataRequest()) claims.add("訊息要求或涉及敏感資料");

        var evidence = new java.util.ArrayList<String>();
        evidence.add("原始訊息已保留");
        if (!collected.urls().isEmpty()) evidence.add("已擷取訊息內網址");
        if (!collected.phoneNumbers().isEmpty()) evidence.add("已擷取訊息內電話");
        if (!collected.accounts().isEmpty()) evidence.add("已擷取訊息內帳號識別項");
        evidence.add("已產生五證、三鏡、Scam DNA、攻擊鏈、反證與 Unknown 結果");

        var identifiers = new java.util.ArrayList<String>();
        identifiers.addAll(collected.urls());
        identifiers.addAll(collected.phoneNumbers());
        identifiers.addAll(collected.accounts());

        var prep = new Report165Preparation(
            "提供給使用者整理官方諮詢／檢舉／報案所需的案件摘要與佐證索引",
            List.copyOf(evidence), List.copyOf(identifiers),
            "必須由使用者自行確認後，前往官方 165 管道處理；系統不自動送出。",
            "https://165.npa.gov.tw/"
        );

        return new EvidencePack(caseId, text, core, List.copyOf(claims), collected.urls(),
            collected.phoneNumbers(), collected.accounts(), five, lens, dna, chain, counter,
            unknowns, decision.riskScore(), decision.confidenceScore(),
            decision.conclusion(), verification, gateway, prep);
    }
}
