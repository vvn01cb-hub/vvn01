package com.scamtruth;

import com.scamtruth.confidence.ConfidenceEngine;
import com.scamtruth.evidence.EvidenceItem;
import com.scamtruth.evidence.FiveEvidence;
import com.scamtruth.risk.RiskEngine.RiskResult;
import com.scamtruth.unknown.UnknownEngine.UnknownResult;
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
        var result = engine.calculate(lowRisk, emptyEvidence(),
            new UnknownResult(List.of("source not verified"), 50), null);
        assertEquals(40, result.score());
        assertEquals("MEDIUM", result.level());
    }

    @Test
    void appliesInsufficientIndependentCounterEvidencePenalty() {
        var counter = new com.scamtruth.evidence.CounterEvidenceEngine.CounterEvidenceResult(
            List.of("no independent counter evidence"), true);
        assertEquals(47, engine.calculate(lowRisk, emptyEvidence(), null, counter).score());
    }

    @Test
    void unverifiedEvidenceMustNotIncreaseConfidence() {
        var unverified = new EvidenceItem("claim", "unverified claim", "user input", 90,
            EvidenceItem.Direction.SUPPORT, 100, "not independently verified");
        var evidence = new FiveEvidence(List.of(unverified), List.of(), List.of(), List.of(), List.of());
        assertEquals(50, engine.calculate(lowRisk, evidence).score());
    }

    @Test
    void observedEvidenceMustNotIncreaseConfidence() {
        var observed = new EvidenceItem("claim", "observed claim", "source", 90,
            EvidenceItem.Direction.SUPPORT, 100, "observed only",
            EvidenceItem.SourceType.OFFICIAL, EvidenceItem.EvidenceStatus.OBSERVED, false);
        var evidence = new FiveEvidence(List.of(observed), List.of(), List.of(), List.of(), List.of());
        assertEquals(50, engine.calculate(lowRisk, evidence).score());
    }

    @Test
    void independentlyVerifiedEvidenceMayContributeToConfidence() {
        var verified = new EvidenceItem("claim", "verified claim", "official verifier", 90,
            EvidenceItem.Direction.SUPPORT, 100, "independently verified",
            EvidenceItem.SourceType.OFFICIAL, EvidenceItem.EvidenceStatus.VERIFIED, true);
        var evidence = new FiveEvidence(List.of(verified), List.of(), List.of(), List.of(), List.of());
        assertEquals(80, engine.calculate(lowRisk, evidence).score());
    }

    @Test
    void userInputCannotBecomeVerifiedEvidenceBySettingStatusAlone() {
        var userInput = new EvidenceItem("claim", "claimed verified", "user input", 90,
            EvidenceItem.Direction.SUPPORT, 100, "user supplied",
            EvidenceItem.SourceType.INPUT, EvidenceItem.EvidenceStatus.VERIFIED, true);
        var evidence = new FiveEvidence(List.of(userInput), List.of(), List.of(), List.of(), List.of());
        assertEquals(50, engine.calculate(lowRisk, evidence).score());
    }

    private FiveEvidence emptyEvidence() {
        return new FiveEvidence(List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
