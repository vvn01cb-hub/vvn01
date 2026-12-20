package com.scamtruth;

import com.scamtruth.dna.ScamDnaEngine.ScamDnaResult;
import com.scamtruth.lens.ThreeLensEngine.ThreeLensResult;
import com.scamtruth.risk.RiskEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskEngineTests {
    private final RiskEngine engine = new RiskEngine();

    @Test
    void returnsLowRiskForNoDetectedSignals() {
        var result = engine.calculate(
            new ThreeLensResult(false, false, false),
            new ScamDnaResult(false, false, false, false, false, false)
        );

        assertEquals(0, result.score());
        assertEquals("LOW", result.level());
    }

    @Test
    void appliesSignalWeightsAndCapsScoreAtOneHundred() {
        var result = engine.calculate(
            new ThreeLensResult(true, true, true),
            new ScamDnaResult(true, true, true, true, true, true)
        );

        assertEquals(100, result.score());
        assertEquals("CRITICAL", result.level());
    }

    @Test
    void mapsRiskThresholdsToExpectedLevels() {
        assertEquals("MEDIUM", engine.calculate(
            new ThreeLensResult(true, false, false),
            new ScamDnaResult(false, false, false, false, false, false)
        ).level());
        assertEquals("HIGH", engine.calculate(
            new ThreeLensResult(false, false, false),
            new ScamDnaResult(true, true, false, false, false, false)
        ).level());
    }
}
