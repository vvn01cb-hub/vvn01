package com.scamtruth.routing;

import org.springframework.stereotype.Service;

@Service
public class RoutingEngine {
    public static final int MIN_AUTO_CONFIDENCE = 70;

    /**
     * Compatibility entry point is deliberately fail-closed for LOW risk:
     * callers without confidence/unknown/counter-evidence context cannot enter AUTO.
     */
    public String route(String riskLevel) {
        return route(riskLevel, 0, 0, false);
    }

    public String route(String riskLevel, int confidenceScore,
                        int evidenceCoverageScore, boolean independentCounterEvidenceSufficient) {
        if (riskLevel == null) return "HUMAN_FIRST";
        return switch (riskLevel) {
            case "CRITICAL", "HIGH" -> "HUMAN_FIRST";
            case "MEDIUM" -> "HUMAN_REVIEW";
            case "LOW" -> confidenceScore >= MIN_AUTO_CONFIDENCE
                    && evidenceCoverageScore == 100
                    && independentCounterEvidenceSufficient
                    ? "AUTO" : "HUMAN_REVIEW";
            default -> "HUMAN_FIRST";
        };
    }
}
