package com.scamtruth.evidence;

import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import com.scamtruth.lens.ThreeLensEngine.ThreeLensResult;
import com.scamtruth.risk.RiskEngine.RiskResult;
import com.scamtruth.attackchain.AttackChainEngine.AttackChainResult;
import com.scamtruth.moneyflow.MoneyFlowEngine.MoneyFlowResult;
import com.scamtruth.scamtype.ScamTypeEngine.ScamTypeResult;
import com.scamtruth.collector.EvidenceCollector.CollectedSignals;
import com.scamtruth.reference.ReferenceCheckEngine.ReferenceResult;

public record EvidenceMatrix(
    FiveEvidence fiveEvidence,
    ThreeLensResult threeLens,
    ScamDnaResult scamDna,
    RiskResult risk,
    CounterEvidenceEngine.CounterEvidenceResult counterEvidence,
    CollectedSignals collectedSignals,
    ReferenceResult references,
    ScamTypeResult scamTypes,
    AttackChainResult attackChain,
    MoneyFlowResult moneyFlow
) {}
