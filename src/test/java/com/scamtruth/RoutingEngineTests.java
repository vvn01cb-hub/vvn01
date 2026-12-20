package com.scamtruth;

import com.scamtruth.routing.RoutingEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoutingEngineTests {
    private final RoutingEngine engine = new RoutingEngine();

    @Test
    void routesCriticalAndHighRiskToHumanFirst() {
        assertEquals("HUMAN_FIRST", engine.route("CRITICAL"));
        assertEquals("HUMAN_FIRST", engine.route("HIGH"));
    }

    @Test
    void routesMediumRiskToHumanReview() {
        assertEquals("HUMAN_REVIEW", engine.route("MEDIUM"));
    }

    @Test
    void lowRiskWithoutDecisionContextCannotEnterAuto() {
        assertEquals("HUMAN_REVIEW", engine.route("LOW"));
    }

    @Test
    void lowRiskRequiresAtLeastHighConfidenceFullCoverageAndIndependentCounterEvidenceForAuto() {
        assertEquals("AUTO", engine.route("LOW", 70, 100, true));
        assertEquals("HUMAN_REVIEW", engine.route("LOW", 69, 100, true));
        assertEquals("HUMAN_REVIEW", engine.route("LOW", 90, 99, true));
        assertEquals("HUMAN_REVIEW", engine.route("LOW", 90, 100, false));
    }

    @Test
    void failsClosedForNullOrUnknownRiskLevels() {
        assertEquals("HUMAN_FIRST", engine.route(null));
        assertEquals("HUMAN_FIRST", engine.route("UNRECOGNIZED"));
    }
}
