package com.scamtruth.confidence;

import com.scamtruth.evidence.EvidenceItem;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.risk.RiskEngine.RiskResult;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
import com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult;
import org.springframework.stereotype.Service;

@Service
public class ConfidenceEngine {
    public ConfidenceResult calculate(RiskResult risk, FiveEvidence evidence) { return calculate(risk, evidence, null, null); }

    public ConfidenceResult calculate(RiskResult risk, FiveEvidence evidence, UnknownResult unknowns, CounterEvidenceResult counter) {
        int contradict = 0, support = 0;
        for (var list : java.util.List.of(evidence.fact(), evidence.source(), evidence.logic(), evidence.psychology(), evidence.counterEvidence())) {
            for (EvidenceItem item : list) {
                // User text, observed signals, legacy UNKNOWN provenance and AI output
                // cannot raise or lower evidential confidence without independent verification.
                if (item.status() != EvidenceItem.EvidenceStatus.VERIFIED
                        || !item.independentlyVerified()
                        || (item.sourceType() != EvidenceItem.SourceType.OFFICIAL
                            && item.sourceType() != EvidenceItem.SourceType.INDEPENDENT)) {
                    continue;
                }
                int weighted = item.strength() * item.confidence() / 100;
                if (item.direction() == EvidenceItem.Direction.CONTRADICT) contradict += weighted; else support += weighted;
            }
        }
        int confidence = Math.max(0, Math.min(100, 50 + support / 3 - contradict / 3));
        if (unknowns != null) confidence -= Math.max(0, (100 - unknowns.evidenceCoverageScore()) / 5);
        if (counter != null && counter.insufficientIndependentCounterEvidence()) confidence -= 3;
        confidence = Math.max(0, Math.min(100, confidence));
        String level = confidence >= 70 ? "HIGH" : confidence >= 40 ? "MEDIUM" : "LOW";
        return new ConfidenceResult(confidence, level);
    }
    public record ConfidenceResult(int score, String level) {}
}
