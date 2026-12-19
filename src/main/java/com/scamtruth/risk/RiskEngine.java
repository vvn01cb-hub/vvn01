package com.scamtruth.risk;

import com.scamtruth.attackchain.AttackChainEngine.AttackChainResult;
import com.scamtruth.core.CoreOptimizationEngine.CoreOptimizationResult;
import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult;
import com.scamtruth.lens.ThreeLensEngine.ThreeLensResult;
import com.scamtruth.moneyflow.MoneyFlowEngine.MoneyFlowResult;
import com.scamtruth.scamtype.ScamTypeEngine.ScamTypeResult;
import org.springframework.stereotype.Service;

@Service
public class RiskEngine {
    public RiskResult calculate(ThreeLensResult lens, ScamDnaResult dna) {
        return calculate(lens, dna, null, null, null, null, null);
    }

    public RiskResult calculate(ThreeLensResult lens, ScamDnaResult dna,
                                AttackChainResult chain, MoneyFlowResult money,
                                ScamTypeResult types, CounterEvidenceResult counter,
                                CoreOptimizationResult core) {
        int score = 0;
        if (lens.logic()) score += 10;
        if (lens.psychology()) score += 20;
        if (lens.manipulation()) score += 25;
        if (dna.authority()) score += 10;
        if (dna.urgency()) score += 20;
        if (dna.reward()) score += 10;
        if (dna.fear()) score += 15;
        if (dna.action()) score += 25;
        if (dna.isolation()) score += 25;
        if (chain != null && chain.strongChain()) score += 10;
        if (money != null && money.escalationPattern()) score += 15;
        if (types != null && types.multiScam()) score += 10;
        if (counter != null && !counter.insufficientIndependentCounterEvidence()) score -= 8;
        if (core != null) score += core.riskBoost();
        score = Math.max(0, Math.min(score, 100));
        String level = score >= 70 ? "CRITICAL" : score >= 45 ? "HIGH" : score >= 20 ? "MEDIUM" : "LOW";
        return new RiskResult(score, level);
    }
    public record RiskResult(int score, String level) {}
}
