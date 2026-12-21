package com.scamtruth.result;

import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.judge.JudgeDecision;
import com.scamtruth.trace.DecisionTrace;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
import com.scamtruth.verification.VerificationActionEngine.VerificationPlan;
import com.scamtruth.safety.SafetyGateway.SafetyGatewayResult;
import com.scamtruth.keyword.KeywordMatch;
import com.scamtruth.lens.ThreeLensEngine.ThreeLensResult;
import com.scamtruth.collector.EvidenceCollector.CollectedSignals;
import com.scamtruth.reference.ReferenceCheckEngine.ReferenceResult;
import com.scamtruth.scamtype.ScamTypeEngine.ScamTypeResult;
import com.scamtruth.attackchain.AttackChainEngine.AttackChainResult;
import com.scamtruth.moneyflow.MoneyFlowEngine.MoneyFlowResult;
import com.scamtruth.cargo.CargoAiGateway.CargoAiAssessment;
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.fact.FactExtractionEngine.FactExtractionResult;
import java.time.Instant;
import java.util.List;

public record AnalysisResult(
    String status, String caseId, String eventId, String traceId, String channel, String source, Instant receivedAt, String systemVersion, Instant analyzedAt, String originalText,
    CoreOptimizationResult coreOptimization,
    FactExtractionResult factExtraction,
    List<KeywordMatch> keywordMatches, FiveEvidence fiveEvidence, ThreeLensResult threeLens,
    ScamDnaResult scamDna, JudgeDecision decision, UnknownResult unknowns,
    VerificationPlan verificationPlan, SafetyGatewayResult safetyGateway, DecisionTrace decisionTrace,
    CollectedSignals collectedSignals, ReferenceResult references, ScamTypeResult scamTypes,
    AttackChainResult attackChain, MoneyFlowResult moneyFlow, EvidencePack evidencePack, CargoAiAssessment cargoAiAssessment
) {}
