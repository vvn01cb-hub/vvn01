package com.scamtruth;

import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.evidence.EvidenceItem;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.risk.RiskEngine.RiskResult;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfidenceEngineTests {
    private final ConfidenceEngine engine = new ConfidenceEngine();
    private final RiskResult lowRisk = new RiskResult(0, "LOW");

    @Test
    void startsAtNeutralConfidenceWhenEvidenceIsEmpty() {
        var result = engine.calculate(lowRisk, emptyEvidence());
        assertEquals(50, result.score());
        assertEquals("MEDIUM", result.level());
    }

    @Test
    void reducesConfidenceWhenEvidenceCoverageIsIncomplete() {
        var result = engine.calculate(
            lowRisk,
            emptyEvidence(),
            new UnknownResult(List.of("source not verified"), 50),
            null
        );

        assertEquals(40, result.score());
        assertEquals("MEDIUM", result.level());
    }

    @Test
    void appliesInsufficientIndependentCounterEvidencePenalty() {
        var counter = new com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult(
            List.of("no independent counter evidence"), true
        );

        assertEquals(47, engine.calculate(lowRisk, emptyEvidence(), null, counter).score());
    }

    @Disabled("V-26 acceptance is blocked until the evidence-confidence policy is approved; unverified evidence must not increase confidence.")
    @Test
    void unverifiedEvidenceMustNotIncreaseConfidence() {
        var unverified = new EvidenceItem(
            "claim", "unverified claim", "user input", 90,
            EvidenceItem.Direction.SUPPORT, 100, "not independently verified"
        );
        var evidence = new FiveEvidence(List.of(unverified), List.of(), List.of(), List.of(), List.of());

        assertEquals(50, engine.calculate(lowRisk, evidence).score());
    }

    private FiveEvidence emptyEvidence() {
        return new FiveEvidence(List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
