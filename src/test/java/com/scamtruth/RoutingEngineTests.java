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
    void routesLowRiskToAutoUnderCurrentRiskOnlyContract() {
        assertEquals("AUTO", engine.route("LOW"));
    }

    @Test
    void failsClosedForNullOrUnknownRiskLevels() {
        assertEquals("HUMAN_FIRST", engine.route(null));
        assertEquals("HUMAN_FIRST", engine.route("UNRECOGNIZED"));
    }
}
