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
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.fact.FactExtractionEngine.FactExtractionResult;
import com.scamtruth.reference.ReferenceCheckEngine.ReferenceResult;
import com.scamtruth.scamtype.ScamTypeEngine.ScamTypeResult;
import com.scamtruth.attackchain.AttackChainEngine.AttackChainResult;
import com.scamtruth.moneyflow.MoneyFlowEngine.MoneyFlowResult;
import com.scamtruth.cargo.CargoAiGateway.CargoAiAssessment;
import org.springframework.stereotype.Service;
import com.scamtruth.integration.CanonicalInput;
import java.time.Instant;
import java.util.List;

@Service
public class ResultGenerator {
    public static final String SYSTEM_VERSION = "V4.4.0-CORE";
    public AnalysisResult generate(CanonicalInput input, List<KeywordMatch> keywordMatches,
                                   CoreOptimizationResult coreOptimization,
                                   FactExtractionResult factExtraction,
                                   FiveEvidence fiveEvidence, ThreeLensResult threeLens, ScamDnaResult scamDna,
                                   JudgeDecision decision, UnknownResult unknowns, VerificationPlan verificationPlan,
                                   SafetyGatewayResult safetyGateway, DecisionTrace decisionTrace,
                                   com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult counterEvidence,
                                   CollectedSignals collectedSignals, ReferenceResult references,
                                   ScamTypeResult scamTypes, AttackChainResult attackChain, MoneyFlowResult moneyFlow, CargoAiAssessment cargoAiAssessment) {
        var evidencePack = EvidencePack.from(input.caseId(), input.rawText(), collectedSignals, coreOptimization, fiveEvidence, threeLens, scamDna,
            attackChain, counterEvidence, unknowns, decision, verificationPlan, safetyGateway);
        return new AnalysisResult("ANALYZED", input.caseId(), input.eventId(), input.traceId(), input.channel().name(), input.source(), input.receivedAt(), SYSTEM_VERSION, Instant.now(), input.rawText(),
            coreOptimization, factExtraction, keywordMatches == null ? List.of() : List.copyOf(keywordMatches), fiveEvidence, threeLens, scamDna,
            decision, unknowns, verificationPlan, safetyGateway, decisionTrace, collectedSignals, references,
            scamTypes, attackChain, moneyFlow, evidencePack, cargoAiAssessment);
    }
}
